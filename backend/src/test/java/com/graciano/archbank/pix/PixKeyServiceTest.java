package com.graciano.archbank.pix;

import com.graciano.archbank.account.Account;
import com.graciano.archbank.exception.NotFoundException;
import com.graciano.archbank.pix.dto.PixKeyRequest;
import com.graciano.archbank.pix.dto.PixKeyResponse;
import com.graciano.archbank.pix.enums.PixKeyType;
import com.graciano.archbank.security.AuthenticatedUserProvider;
import com.graciano.archbank.user.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.springframework.security.core.Authentication;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class PixKeyServiceTest {

    @Mock
    private PixKeyRepository pixKeyRepository;

    @Mock
    private AuthenticatedUserProvider authenticatedUserProvider;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private PixKeyService pixKeyService;

    @Test
    @DisplayName("Should create CPF pix key successfully")
    void shouldCreateCPFPixKeySuccessfully(){
        PixKeyRequest request = new PixKeyRequest(PixKeyType.CPF);
        User user = buildUser();
        Account account = buildAccount(user, new BigDecimal("100.00"));

        when(authenticatedUserProvider.extractAccount(authentication)).thenReturn(account);
        when(pixKeyRepository.existsByAccountIdAndKeyType(account.getId(), request.keyType())).thenReturn(false);
        when(pixKeyRepository.existsByKeyValue(user.getCpf())).thenReturn(false);
        when(pixKeyRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        PixKeyResponse response = pixKeyService.createPixKey(request, authentication);

        assertEquals(PixKeyType.CPF, response.keyType());
        assertEquals(user.getCpf(), response.keyValue());
        assertNotNull(response.id());

        ArgumentCaptor<PixKey> pixKeyCaptor = ArgumentCaptor.forClass(PixKey.class);
        verify(pixKeyRepository, times(1)).save(pixKeyCaptor.capture());
        PixKey savedPixKey = pixKeyCaptor.getValue();
        assertEquals(account, savedPixKey.getAccount());
        assertEquals(PixKeyType.CPF, savedPixKey.getKeyType());
    }

    @Test
    @DisplayName("Should create email pix key successfully")
    void shouldCreateEmailPixKeySuccessfully(){

    }

    @Test
    @DisplayName("Should create Phone pix key successfully")
    void shouldCreatePhonePixKeySuccessfully(){

    }

    @Test
    @DisplayName("Should create random pix key successfully")
    void shouldCreateRandomPixKeySuccessfully(){

    }

    @Test
    @DisplayName("Should throw DuplicatePixKeyException when user already has an active pix key of that type")
    void shouldThrowDuplicatePixKeyExceptionWhenUserAlreadyHasKeyOfThatType(){

    }

    @Test
    @DisplayName("Should throw DuplicatePixKeyException when the resolved key value already exists")
    void shouldThrowDuplicatePixKeyExceptionWhenKeyValueAlreadyExists(){

    }

    @Test
    @DisplayName("Should throw BadRequestException when user do not have a phone registered")
    void shouldThrowBadRequestExceptionWhenUserDoesNotHaveAPhoneRegistered(){

    }

    @Test
    @DisplayName("Should throw IllegalStateException when could not generate unique random pix key")
    void shouldThrowIllegalStateExceptionWhenCouldNotGenerateUniqueRandomPixKey(){

    }

    @Test
    @DisplayName("Should get a list of pix keys of the user successfully")
    void shouldGetAllPixKeysOfTheUserSuccessfully(){

    }

    @Test
    @DisplayName("Should delete a pix key Successfully")
    void shouldDeletePixKeySuccessfully(){

    }

    @Test
    @DisplayName("Should Throw NotFoundException when pix key not found")
    void shouldThrowNotFoundExceptionWhenPixKeyNotFound(){

    }

    @Test
    @DisplayName("Should throw NotFoundException when user is not allowed to delete the pix key")
    void shouldThrowNotFoundExceptionWhenUserIsNotAllowedToDeleteThePixKey(){

    }

    private User buildUser() {
        return User.builder()
                .id(UUID.randomUUID())
                .name("Test")
                .cpf("12345678910")
                .email("test@email.com")
                .build();
    }

    private Account buildAccount(User user, BigDecimal balance) {
        return Account.builder()
                .id(UUID.randomUUID())
                .user(user)
                .accountNumber("123456789")
                .balance(balance)
                .build();
    }

}
