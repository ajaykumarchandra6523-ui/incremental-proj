package com.edutech.progressive.repository;

import com.edutech.progressive.entity.Accounts;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AccountRepository
        extends JpaRepository<Accounts, Integer> {

    List<Accounts> findByCustomerId(int customerId);

    Accounts findByAccountId(int accountId);

    void deleteByCustomerId(int customerId);
}