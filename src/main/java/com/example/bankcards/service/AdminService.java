package com.example.bankcards.service;

import com.example.bankcards.dto.CardResponseDTO;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AdminService {

    private CardRepository cardRepository;


    @Transactional
    public Card createCard(Card card) {
        card.setStatus(CardStatus.ACTIVE);
        return cardRepository.save(card);
    }

    @Transactional
    public Page<CardResponseDTO> findAll(Pageable pageable) {
        return cardRepository.findAll(pageable).
                map(CardResponseDTO::new);
    }

    @Transactional
    public void changeStatus(Long id, CardStatus status) {
        Card card = cardRepository.findById(id).orElseThrow(()->new EntityNotFoundException("Card is not found"));
        card.setStatus(status);
        cardRepository.save(card);
    }

    public void delete(Long id) {
        if(!cardRepository.existsById(id)){
            throw new EntityNotFoundException("Cannot delete. Card not found with that ID: " + id);
        }
        cardRepository.deleteById(id);
    }
}
