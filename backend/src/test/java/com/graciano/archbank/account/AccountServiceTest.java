package com.graciano.archbank.account;

import com.graciano.archbank.account.dto.AccountResponse;
import com.graciano.archbank.security.AuthenticatedUserProvider;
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
class AccountServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private AuthenticatedUserProvider authenticatedUserProvider;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private AccountService accountService;

    @Test
    @DisplayName("Should create account with correct defaults linked to the user")
    void shouldCreateAccountSuccessfully() {
        User firstUser = buildUser();
        User seconUser = User.builder()
                .name("Other")
                .cpf("00000000000")
                .email("other@email.com")
                .build();

        when(accountRepository.getNextSequenceValue()).thenReturn(1L);
        when(accountRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        Account resultFirstUser = accountService.createAccount(firstUser);
        Account resultSecondUser = accountService.createAccount(seconUser);

        assertNotNull(resultFirstUser);
        assertSame(firstUser, resultFirstUser.getUser());
        assertSame(seconUser, resultSecondUser.getUser());
        assertNotEquals(resultFirstUser.getUser(), resultSecondUser.getUser());
        assertEquals("0001", resultFirstUser.getBranch());
        assertEquals(0, BigDecimal.ZERO.compareTo(resultFirstUser.getBalance()));
        assertTrue(resultFirstUser.getIsActive());
        verify(accountRepository, times(2)).getNextSequenceValue();
        verify(accountRepository, times(2)).save(any(Account.class));
    }

    @Test
    @DisplayName("Should get the authenticated user's account successfully")
    void shouldGetUserAccountSuccessfully(){
        User user = buildUser();
        Account account = buildAccount(user, new BigDecimal("100.00"));

        when(authenticatedUserProvider.extractAccount(authentication)).thenReturn(account);

        AccountResponse response = accountService.getMyAccount(authentication);

        assertEquals(account.getId(), response.id());
        assertEquals(account.getAccountNumber(), response.accountNumber());
        assertEquals(account.getBranch(), response.branch());
        assertEquals(0, account.getBalance().compareTo(response.balance()));
    }

    @Test
    @DisplayName("Should generate a 10 digit numeric account number")
    void shouldGenerateAccountNumberWithTenDigits() {
        when(accountRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        when(accountRepository.getNextSequenceValue()).thenReturn(1L);

        Account result = accountService.createAccount(buildUser());

        assertTrue(result.getAccountNumber().matches("\\d{10}"),
                "Account number should contain exactly 10 digits");
    }

    @Test
    @DisplayName("Should generate distinct account numbers for different sequence values")
    void shouldGenerateDistinctAccountNumbersForDifferentSequenceValues(){
        when(accountRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        when(accountRepository.getNextSequenceValue()).thenReturn(1L);
        Account first = accountService.createAccount(buildUser());

        when(accountRepository.getNextSequenceValue()).thenReturn(2L);
        Account second = accountService.createAccount(buildUser());

        assertNotEquals(first.getAccountNumber(), second.getAccountNumber());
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