package com.edutech.progressive.service.impl;

import com.edutech.progressive.entity.Transactions;
import com.edutech.progressive.entity.Accounts;

import com.edutech.progressive.exception.AccountNotFoundException;
import com.edutech.progressive.exception.OutOfBalanceException;
import com.edutech.progressive.exception.WithdrawalLimitException;

import com.edutech.progressive.repository.AccountRepository;
import com.edutech.progressive.repository.TransactionRepository;
import com.edutech.progressive.service.TransactionService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@Service
public class TransactionServiceImplJpa implements TransactionService {

    private TransactionRepository transactionRepository;
    private AccountRepository accountRepository;

    public TransactionServiceImplJpa() {
    }

    @Autowired
    public TransactionServiceImplJpa(
            TransactionRepository transactionRepository,
            AccountRepository accountRepository) {

        this.transactionRepository = transactionRepository;
        this.accountRepository = accountRepository;
    }

    @Override
    public List<Transactions> getAllTransactions() {

        return transactionRepository.findAll();
    }

    @Override
    public Transactions getTransactionById(int transactionId) {

        return transactionRepository.findById(transactionId)
                .orElse(null);
    }

    @Override
    @Transactional(rollbackFor = SQLException.class)
    public int addTransaction(Transactions transaction)
            throws SQLException {

        int accountId = transaction.getAccountId();

        Accounts account = accountRepository.findById(accountId)
                .orElse(null);

        if (account == null) {
            account = accountRepository.findByAccountId(accountId);
        }

        if (account == null) {
            throw new AccountNotFoundException(
                    "Account not found with ID: " + accountId);
        }

        double balance = account.getBalance();
        double amount = transaction.getAmount();

        String type = transaction.getTransactionType();

        if ("DEBIT".equalsIgnoreCase(type)
                || "WITHDRAWAL".equalsIgnoreCase(type)
                || "WITHDRAW".equalsIgnoreCase(type)) {

            if (amount > 30000) {

                throw new WithdrawalLimitException(
                        "Withdrawal limit exceeded");
            }

            if (amount > balance) {

                throw new OutOfBalanceException(
                        "Insufficient account balance");
            }

            account.setBalance(balance - amount);

        } else if ("CREDIT".equalsIgnoreCase(type)
                || "DEPOSIT".equalsIgnoreCase(type)) {

            account.setBalance(balance + amount);
        }

        accountRepository.save(account);

        transaction.setAccount(account);

        Transactions savedTransaction =
                transactionRepository.save(transaction);

        return savedTransaction.getTransactionId();
    }

    @Override
    public void updateTransaction(Transactions transaction) {

        transactionRepository.save(transaction);
    }

    @Override
    public void deleteTransaction(int transactionId) {

        transactionRepository.deleteById(transactionId);
    }

    @Override
    public List<Transactions> getTransactionsByCustomerId(
            int customerId) throws SQLException {

        List<Accounts> accounts =
                accountRepository.findByCustomerId(customerId);

        if (accounts == null || accounts.isEmpty()) {

            throw new AccountNotFoundException(
                    "No accounts found for customer ID: "
                            + customerId);
        }

        List<Transactions> transactions = new ArrayList<>();

        for (Accounts account : accounts) {

            List<Transactions> accountTransactions =
                    transactionRepository.findByAccountAccountId(
                            account.getAccountId());

            if (accountTransactions != null) {
                transactions.addAll(accountTransactions);
            }
        }

        return transactions;
    }
}