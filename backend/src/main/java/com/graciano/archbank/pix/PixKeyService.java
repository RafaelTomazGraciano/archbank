package com.graciano.archbank.pix;

import com.graciano.archbank.account.Account;
import com.graciano.archbank.exception.BadRequestException;
import com.graciano.archbank.exception.DuplicatePixKeyException;
import com.graciano.archbank.exception.NotFoundException;
import com.graciano.archbank.pix.dto.PixKeyRequest;
import com.graciano.archbank.pix.dto.PixKeyResponse;
import com.graciano.archbank.pix.enums.PixKeyType;
import com.graciano.archbank.security.AuthenticatedUserProvider;
import com.graciano.archbank.user.User;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PixKeyService {

    private final PixKeyRepository pixKeyRepository;
    private final AuthenticatedUserProvider authenticatedUserProvider;

    @Transactional
    public PixKeyResponse createPixKey(PixKeyRequest request, Authentication authentication){
        Account account = authenticatedUserProvider.extractAccount(authentication);

        if(pixKeyRepository.existsByAccountIdAndKeyType(account.getId(), request.keyType())){
            throw new DuplicatePixKeyException("You already have an active pix key of type " + request.keyType());
        }

        String keyValue = getKeyValue(request.keyType(), account.getUser());

        PixKey pixKey = PixKey.builder()
                .account(account)
                .keyType(request.keyType())
                .keyValue(keyValue)
                .build();

        pixKey = pixKeyRepository.save(pixKey);

        return toResponse(pixKey);
    }

    @Transactional(readOnly = true)
    public List<PixKeyResponse> getListOfMyPixKeys(Authentication authentication){
        User user = authenticatedUserProvider.getUser(authentication);

        return pixKeyRepository.findAllByAccountUserId(user.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }


    @Transactional
    public void deletePixKey(UUID id, Authentication authentication) {
        User user = authenticatedUserProvider.getUser(authentication);

        PixKey pixKey = pixKeyRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Pix key not found"));

        if(!pixKey.getAccount().getUser().getId().equals(user.getId())){
            //not allowed to delete pix key
            throw new NotFoundException("Pix key not found");
        }

        pixKeyRepository.delete(pixKey);
    }

    private String getKeyValue(PixKeyType keyType, User user){
        return switch (keyType){
            case CPF -> validateUnique(user.getCpf());
            case EMAIL -> validateUnique(user.getEmail());
            case PHONE -> {
                if(user.getPhone() == null){
                    throw new BadRequestException("You don't have a phone registered");
                }
                yield validateUnique(user.getPhone());
            }
            case RANDOM -> generateUniqueRandomKey();
        };
    }

    private String validateUnique(String keyValue) {
        if (pixKeyRepository.existsByKeyValue(keyValue)) {
            throw new DuplicatePixKeyException("That key already exists");
        }
        return keyValue;
    }

    private String generateUniqueRandomKey(){
        String candidate;
        int attempts = 0;
        do {
            candidate = UUID.randomUUID().toString().replace("-", "").substring(0, 16);
            attempts++;
            if (attempts > 5) {
                throw new IllegalStateException("Could not generate a unique random pix key");
            }
        } while (pixKeyRepository.existsByKeyValue(candidate));
        return candidate;
    }

    private PixKeyResponse toResponse(PixKey pixKeys){
        return new PixKeyResponse(
                pixKeys.getId(),
                pixKeys.getKeyType(),
                pixKeys.getKeyValue(),
                pixKeys.getCreatedAt()
        );
    }

}
