package com.graciano.archbank.security;


import com.graciano.archbank.account.Account;
import com.graciano.archbank.account.AccountRepository;
import com.graciano.archbank.user.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AuthenticatedUserProviderTest {

    @Mock
    private Authentication authentication;

    @Mock
    private CustomUserDetails customUserDetails;

    @Mock
    private AccountRepository accountRepository;

    @InjectMocks
    private AuthenticatedUserProvider authenticatedUserProvider;

    @Test
    @DisplayName("Should return the authenticated user when principal is a CustomUserDetails instance")
    void shouldReturnAuthenticatedUserSuccessfully() {
        User user = buildUser();

        when(authentication.getPrincipal()).thenReturn(customUserDetails);
        when(customUserDetails.getUser()).thenReturn(user);

        User result = authenticatedUserProvider.getUser(authentication);

        assertEquals(user, result);
        verify(authentication).getPrincipal();
        verify(customUserDetails).getUser();
    }

    @Test
    @DisplayName("Should extract the account from user by JWT Authetication successfully")
    void shouldExtractAccountSuccesfully(){
        User user = buildUser();
        Account account = buildAccount(user, new BigDecimal("100.00"));

        when(authentication.getPrincipal()).thenReturn(customUserDetails);
        when(authenticatedUserProvider.getUser(authentication)).thenReturn(user);
        when(accountRepository.findByUser(user)).thenReturn(account);

        Account result = authenticatedUserProvider.extractAccount(authentication);

        assertEquals(account, result);
        verify(accountRepository).findByUser(user);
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
