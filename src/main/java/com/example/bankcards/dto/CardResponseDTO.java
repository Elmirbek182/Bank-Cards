package com.example.bankcards.dto;

import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class CardResponseDTO {
    private Long id;
    private String maskedCardNumber;
    private String owner;
    private LocalDate validityPeriod;
    private CardStatus status;
    private BigDecimal balance;

    public CardResponseDTO(Card card) {
        this.id = card.getId();
        this.maskedCardNumber = card.getCard_number();
        this.owner = card.getOwner();
        this.validityPeriod = card.getValidityPeriod();
        this.status = card.getStatus();
        this.balance = card.getBalance();
    }
}
