package com.edutech.progressive.service.impl;

import com.edutech.progressive.entity.Accounts;
import com.edutech.progressive.exception.AccountNotFoundException;
import com.edutech.progressive.repository.AccountRepository;
import com.edutech.progressive.repository.TransactionRepository;
import com.edutech.progressive.service.AccountService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.transaction.Transactional;
import java.sql.SQLException;
import java.util.Collections;
import java.util.List;

@Service
public class AccountServiceImplJpa implements AccountService {

    private final AccountRepository accountRepository;

    @Autowired(required = false)
    private TransactionRepository transactionRepository;

    // Constructor required by earlier tests
    @Autowired
    public AccountServiceImplJpa(
            AccountRepository accountRepository) {

        this.accountRepository = accountRepository;
    }

    // 1. Get all accounts
    @Override
    public List<Accounts> getAllAccounts() throws SQLException {

        return accountRepository.findAll();
    }

    // 2. Get accounts belonging to a customer
    @Override
    public List<Accounts> getAccountsByUser(int customerId)
            throws SQLException {

        return accountRepository.findByCustomerId(customerId);
    }

    // 3. Get account by ID
    @Override
    public Accounts getAccountById(int accountId) {

        Accounts account =
                accountRepository.findByAccountId(accountId);

        if (account == null) {

            throw new AccountNotFoundException(
                    "Account not found with ID: " + accountId);
        }

        return account;
    }

    // 4. Add account
    @Override
    public int addAccount(Accounts accounts) {

        Accounts savedAccount =
                accountRepository.save(accounts);

        return savedAccount != null
                ? savedAccount.getAccountId()
                : -1;
    }

    // 5. Update account
    @Override
    public void updateAccount(Accounts accounts) {

        accountRepository.save(accounts);
    }

    // 6. Delete account and associated transactions
    @Override
    @Transactional
    public void deleteAccount(int accountId) {

        if (transactionRepository != null) {
            transactionRepository.deleteByAccountId(accountId);
        }

        accountRepository.deleteById(accountId);
    }

    // 7. Get accounts sorted by balance
    @Override
    public List<Accounts> getAllAccountsSortedByBalance()
            throws SQLException {

        List<Accounts> accounts =
                accountRepository.findAll();

        Collections.sort(accounts);

        return accounts;
    }
}