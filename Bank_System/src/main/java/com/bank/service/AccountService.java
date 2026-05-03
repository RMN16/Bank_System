package com.bank.service;

import com.bank.dto.AccountRequestDTO;
import com.bank.exception.BusinessException;
import com.bank.model.Account;
import com.bank.model.Client;
import com.bank.repository.AccountRepository;
import com.bank.repository.ClientRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;

@Service
public class AccountService {

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private ClientRepository clientRepository;

    @Transactional
    public Account openAccount(AccountRequestDTO request) {
        // Validate client exists
        Client client = clientRepository.findById(request.getClientId())
                .orElseThrow(() -> new BusinessException("Client not found with id: " + request.getClientId()));

        // Check for duplicate IBAN
        if (accountRepository.existsByIban(request.getIban())) {
            throw new BusinessException("Account with IBAN " + request.getIban() + " already exists");
        }

        // Validate initial deposit is not negative
        if (request.getInitialDeposit().compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException("Initial deposit cannot be negative");
        }

        // Create new account
        Account account = new Account(
                request.getIban(),
                request.getInitialDeposit(),
                Account.AccountStatus.ACTIVE,
                client
        );

        return accountRepository.save(account);
    }

    public Account getAccountById(Long id) {
        return accountRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Account not found with id: " + id));
    }

    @Transactional
    public void closeAccount(Long accountId, Long clientId) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new BusinessException("Account not found with id: " + accountId));

        // Verify account belongs to client
        if (!account.getClient().getId().equals(clientId)) {
            throw new BusinessException("Account does not belong to the specified client");
        }

        // Verify account has zero balance
        if (account.getBalance().compareTo(BigDecimal.ZERO) != 0) {
            throw new BusinessException("Cannot close account with non-zero balance");
        }

        account.setStatus(Account.AccountStatus.CLOSED);
        accountRepository.save(account);
    }
}