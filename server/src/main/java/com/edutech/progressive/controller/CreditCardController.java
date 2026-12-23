package com.edutech.progressive.controller;

import com.edutech.progressive.entity.CreditCard;
import com.edutech.progressive.service.CreditCardService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/credit-cards")
public class CreditCardController {

    private final CreditCardService creditCardService;

    @Autowired
    public CreditCardController(CreditCardService creditCardService) {
        this.creditCardService = creditCardService;
    }

    // GET /credit-cards
    @GetMapping
    public ResponseEntity<List<CreditCard>> getAllCreditCards() {
        try {
            return ResponseEntity.ok(
                    creditCardService.getAllCreditCards()
            );
        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .build();
        }
    }

    // GET /credit-cards/{id}
    @GetMapping("/{id}")
    public ResponseEntity<CreditCard> getCreditCardById(
            @PathVariable Long id) {

        try {
            CreditCard card = creditCardService.getCreditCardById(id);

            if (card == null) {
                return ResponseEntity.notFound().build();
            }

            return ResponseEntity.ok(card);

        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .build();
        }
    }

    // POST /credit-cards
    @PostMapping
    public ResponseEntity<CreditCard> createCreditCard(
            @RequestBody CreditCard creditCard) {

        try {
            if (creditCard == null ||
                    creditCard.getCardNumber() == null ||
                    creditCard.getCardNumber().trim().isEmpty() ||
                    creditCard.getCardHolderName() == null ||
                    creditCard.getCardHolderName().trim().isEmpty()) {

                return ResponseEntity.badRequest().build();
            }

            CreditCard saved = creditCardService.createCreditCard(creditCard);

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(saved);

        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .build();
        }
    }

    // PUT /credit-cards/{id}
    @PutMapping("/{id}")
    public ResponseEntity<Void> updateCreditCard(
            @PathVariable Long id,
            @RequestBody CreditCard creditCard) {

        try {
            if (creditCard == null ||
                    creditCard.getCardNumber() == null ||
                    creditCard.getCardNumber().trim().isEmpty() ||
                    creditCard.getCardHolderName() == null ||
                    creditCard.getCardHolderName().trim().isEmpty()) {

                return ResponseEntity.badRequest().build();
            }

            CreditCard existing = creditCardService.getCreditCardById(id);

            if (existing == null) {
                return ResponseEntity.notFound().build();
            }

            creditCard.setId(id);
            creditCardService.updateCreditCard(creditCard);

            return ResponseEntity.ok().build();

        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .build();
        }
    }

    // DELETE /credit-cards/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCreditCard(
            @PathVariable Long id) {

        try {
            CreditCard existing = creditCardService.getCreditCardById(id);

            if (existing == null) {
                return ResponseEntity.notFound().build();
            }

            creditCardService.deleteCreditCard(id);

            return ResponseEntity.noContent().build();

        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .build();
        }
    }
}