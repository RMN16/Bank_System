package com.bank.service;

import com.bank.dto.AccountRequestDTO;
import com.bank.exception.BusinessException;
import com.bank.model.Account;
import com.bank.model.Client;
import com.bank.model.IndividualClient;
import com.bank.repository.AccountRepository;
import com.bank.repository.ClientRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private ClientRepository clientRepository;

    @InjectMocks
    private AccountService accountService;

    private AccountRequestDTO request;
    private Client client;

    @BeforeEach
    void setUp() {
        request = new AccountRequestDTO();
        request.setClientId(1L);
        request.setIban("BG80BNBG96611020345678");
        request.setInitialDeposit(new BigDecimal("1000.00"));

        client = new IndividualClient("John", "Doe", "1234567890");
        client.setId(1L);
    }

    @Test
    void openAccount_Success() {
        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));
        when(accountRepository.existsByIban(anyString())).thenReturn(false);
        when(accountRepository.save(any(Account.class))).thenAnswer(invocation -> {
            Account account = invocation.getArgument(0);
            account.setId(1L);
            return account;
        });

        Account result = accountService.openAccount(request);

        assertNotNull(result);
        assertEquals("BG80BNBG96611020345678", result.getIban());
        assertEquals(new BigDecimal("1000.00"), result.getBalance());
        assertEquals(Account.AccountStatus.ACTIVE, result.getStatus());
        verify(accountRepository, times(1)).save(any(Account.class));
    }

    @Test
    void openAccount_ClientNotFound_ThrowsException() {
        when(clientRepository.findById(1L)).thenReturn(Optional.empty());

        BusinessException exception = assertThrows(BusinessException.class,
                () -> accountService.openAccount(request));
        assertEquals("Client not found with id: 1", exception.getMessage());
    }

    @Test
    void openAccount_DuplicateIBAN_ThrowsException() {
        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));
        when(accountRepository.existsByIban(request.getIban())).thenReturn(true);

        BusinessException exception = assertThrows(BusinessException.class,
                () -> accountService.openAccount(request));
        assertEquals("Account with IBAN BG80BNBG96611020345678 already exists", exception.getMessage());
    }

    @Test
    void openAccount_NegativeInitialDeposit_ThrowsException() {
        request.setInitialDeposit(new BigDecimal("-100.00"));
        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));
        when(accountRepository.existsByIban(anyString())).thenReturn(false);

        BusinessException exception = assertThrows(BusinessException.class,
                () -> accountService.openAccount(request));
        assertEquals("Initial deposit cannot be negative", exception.getMessage());
    }
}