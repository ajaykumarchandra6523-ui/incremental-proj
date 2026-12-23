package com.edutech.progressive.service.impl;

import com.edutech.progressive.entity.Customers;
import com.edutech.progressive.service.CustomerService;

import org.springframework.stereotype.Service;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class CustomerServiceImplArraylist implements CustomerService {

    private final List<Customers> customersList = new ArrayList<>();

    @Override
    public List<Customers> getAllCustomers() throws SQLException {
        return customersList;
    }

    @Override
    public Customers getCustomerById(int customerId) throws SQLException {

        for (Customers customer : customersList) {
            if (customer.getCustomerId() == customerId) {
                return customer;
            }
        }

        return null;
    }

    @Override
    public int addCustomer(Customers customers) throws SQLException {

        customersList.add(customers);

        return customers.getCustomerId();
    }

    @Override
    public void updateCustomer(Customers customers) throws SQLException {

        for (int i = 0; i < customersList.size(); i++) {

            if (customersList.get(i).getCustomerId()
                    == customers.getCustomerId()) {

                customersList.set(i, customers);
                return;
            }
        }
    }

    @Override
    public void deleteCustomer(int customerId) throws SQLException {

        customersList.removeIf(
                customer -> customer.getCustomerId() == customerId
        );
    }

    @Override
    public List<Customers> getAllCustomersSortedByName()
            throws SQLException {

        List<Customers> sortedCustomers =
                new ArrayList<>(customersList);

        Collections.sort(sortedCustomers);

        return sortedCustomers;
    }
}