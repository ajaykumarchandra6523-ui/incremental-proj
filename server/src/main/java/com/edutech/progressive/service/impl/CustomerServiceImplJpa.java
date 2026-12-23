package com.edutech.progressive.service.impl;

import java.sql.SQLException;
import java.util.List;

import javax.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.edutech.progressive.entity.Customers;
import com.edutech.progressive.exception.CustomerAlreadyExistsException;
import com.edutech.progressive.repository.CustomerRepository;
import com.edutech.progressive.repository.AccountRepository;
import com.edutech.progressive.repository.TransactionRepository;
import com.edutech.progressive.service.CustomerService;

@Service
public class CustomerServiceImplJpa implements CustomerService {

    private final CustomerRepository customerRepository;

    @Autowired(required = false)
    private AccountRepository accountRepository;

    @Autowired(required = false)
    private TransactionRepository transactionRepository;

    @Autowired
    public CustomerServiceImplJpa(
            CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    private void validateRole(Customers customers) {

        if (customers == null) {
            throw new IllegalArgumentException(
                    "Customer cannot be null");
        }

        String role = customers.getRole();

        if (role == null || role.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Customer role cannot be null or empty");
        }

        role = role.trim().toUpperCase();

        if (!role.equals("USER") && !role.equals("ADMIN")) {
            throw new IllegalArgumentException(
                    "Role must be USER or ADMIN");
        }

        customers.setRole(role);
    }

    @Override
    public List<Customers> getAllCustomers()
            throws SQLException {

        return customerRepository.findAll();
    }

    @Override
    public Customers getCustomerById(int customerId)
            throws SQLException {

        return customerRepository.findById(customerId)
                .orElse(null);
    }

    @Override
    public int addCustomer(Customers customers)
            throws SQLException {

        validateRole(customers);

        Customers existingCustomer =
                customerRepository.findByEmail(
                        customers.getEmail());

        if (existingCustomer != null) {
            throw new CustomerAlreadyExistsException(
                    "Customer already exists with email: "
                            + customers.getEmail());
        }

        Customers savedCustomer =
                customerRepository.save(customers);

        return savedCustomer.getCustomerId();
    }

    @Override
    public void updateCustomer(Customers customers)
            throws SQLException {

        validateRole(customers);

        Customers existingCustomer =
                customerRepository.findByEmail(
                        customers.getEmail());

        if (existingCustomer != null
                && existingCustomer.getCustomerId()
                != customers.getCustomerId()) {

            throw new CustomerAlreadyExistsException(
                    "Customer already exists with email: "
                            + customers.getEmail());
        }

        customerRepository.save(customers);
    }

    @Override
    @Transactional
    public void deleteCustomer(int customerId)
            throws SQLException {

        if (transactionRepository != null) {
            transactionRepository.deleteByCustomerId(customerId);
        }

        if (accountRepository != null) {
            accountRepository.deleteByCustomerId(customerId);
        }

        customerRepository.deleteById(customerId);
    }

    @Override
    public List<Customers> getAllCustomersSortedByName()
            throws SQLException {

        return customerRepository.findAll(
                Sort.by(Sort.Direction.ASC, "name"));
    }
}