package com.example.bankcards.service;

import com.example.bankcards.dto.CardResponseDTO;
import com.example.bankcards.dto.TransferRequest;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.entity.User;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.nio.file.AccessDeniedException;


@Service
@RequiredArgsConstructor
public class UserService {

    private CardRepository cardRepository;
    private UserRepository userRepository;

    @Transactional
    public void lockCard(Long id) throws AccessDeniedException {
        Card card = cardRepository.findById(id).orElseThrow(()-> new EntityNotFoundException("Card not found"));
        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        if(!card.getUser().getUsername().equals(currentUsername)){
            throw new AccessDeniedException("You are not the owner of this card!");
        }

        card.setStatus(CardStatus.BLOCKED);
        cardRepository.save(card);
    }

    public void transferBetweenCards(TransferRequest request) throws AccessDeniedException {
        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();

        Card fromCard = cardRepository.findById(request.getFromCardId()).orElseThrow(()->new EntityNotFoundException("Card is not found"));
        Card toCard = cardRepository.findById(request.getToCardId()).orElseThrow(()->new EntityNotFoundException("Card is not found"));

        if(!fromCard.getUser().getUsername().equals(currentUsername)){
            throw new AccessDeniedException("Transaction denies. You are not the owner!");
        }

        if(fromCard.getStatus() != CardStatus.ACTIVE){
            throw new IllegalStateException("Transaction failed. Your card status is not ACTIVE!");
        }

        if(toCard.getStatus() != CardStatus.ACTIVE){
            throw new IllegalStateException("Transaction failed. Your card status is not ACTIVE!");
        }

        BigDecimal amount = request.getAmount();
        if(amount.compareTo(BigDecimal.ZERO) <= 0){
            throw new IllegalArgumentException("Transfer amount must be greater than zero!");
        }

        if(fromCard.getBalance().compareTo(amount) < 0){
            throw new IllegalArgumentException("Insufficient funds on your card");
        }

        fromCard.setBalance(fromCard.getBalance().subtract(amount));
        toCard.setBalance(toCard.getBalance().add(amount));

        cardRepository.save(fromCard);
        cardRepository.save(toCard);
    }

    @Transactional
    public Page<CardResponseDTO> getCardsByUsername(String username, Pageable pageable) {
        User user = userRepository.findByUsername(username).orElseThrow(()-> new EntityNotFoundException("User is not found by that username"));
        return cardRepository.findByUser(user, pageable).map(CardResponseDTO::new);
    }
}
