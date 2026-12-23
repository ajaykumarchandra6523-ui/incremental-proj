package com.edutech.progressive.service;

import com.edutech.progressive.entity.CreditCard;
import com.edutech.progressive.repository.CreditCardRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CreditCardService {

    private final CreditCardRepository creditCardRepository;

    @Autowired
    public CreditCardService(CreditCardRepository creditCardRepository) {
        this.creditCardRepository = creditCardRepository;
    }

    // Get all credit cards
    public List<CreditCard> getAllCreditCards() {
        return creditCardRepository.findAll();
    }

    // Get credit card by ID
    public CreditCard getCreditCardById(Long id) {
        return creditCardRepository.findById(id).orElse(null);
    }

    // Create credit card
    public CreditCard createCreditCard(CreditCard creditCard) {
        return creditCardRepository.save(creditCard);
    }

    // Update credit card
    public void updateCreditCard(CreditCard creditCard) {
        creditCardRepository.save(creditCard);
    }

    // Delete credit card
    public void deleteCreditCard(Long id) {
        creditCardRepository.deleteById(id);
    }
}