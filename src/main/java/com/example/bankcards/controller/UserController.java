package com.example.bankcards.controller;


import com.example.bankcards.dto.CardResponseDTO;
import com.example.bankcards.dto.TransferRequest;
import com.example.bankcards.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.nio.file.AccessDeniedException;

@RestController
@RequestMapping("/api/user/cards")
@RequiredArgsConstructor
@PreAuthorize("hasRole('USER')")
public class UserController {

    private UserService service;

    @GetMapping
    public ResponseEntity<Page<CardResponseDTO>> getMyCards(@AuthenticationPrincipal UserDetails userDetails, Pageable pageable){
        return ResponseEntity.ok(service.getCardsByUsername(userDetails.getUsername(), pageable));
    }

    @PostMapping("/transfer")
    public ResponseEntity<String> makeTransfer(@RequestBody TransferRequest request) throws AccessDeniedException {
        service.transferBetweenCards(request);
        return ResponseEntity.ok("Transfer successful");
    }

    @PutMapping("/{id}/lock")
    public ResponseEntity<String> requestLock(@PathVariable Long id) throws AccessDeniedException {
        service.lockCard(id);
        return ResponseEntity.ok("Card lock requested and processed");
    }

}
