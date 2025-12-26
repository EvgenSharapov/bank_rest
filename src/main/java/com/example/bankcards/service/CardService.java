package com.example.bankcards.service;

import com.example.bankcards.dto.CardFilterRequest;
import com.example.bankcards.dto.request.CardStatusRequest;
import com.example.bankcards.dto.request.CreateCardRequest;
import com.example.bankcards.dto.response.CardResponse;
import com.example.bankcards.entity.Card;
import org.springframework.data.domain.Page;

import java.math.BigDecimal;
import java.util.List;

public interface CardService {
    CardResponse createCard(CreateCardRequest request);
    CardResponse getCardById(Long id);
    CardResponse getCardByNumber(String cardNumber);
    Page<CardResponse> getUserCards(CardFilterRequest filterRequest);
    Page<CardResponse> getAllCards(CardFilterRequest filterRequest);
    CardResponse updateCardStatus(Long cardId, CardStatusRequest request);
    CardResponse activateCard(Long cardId);
    CardResponse blockCard(Long cardId, String reason);
    CardResponse unblockCard(Long cardId);
    void deleteCard(Long cardId);
    BigDecimal getCardBalance(Long cardId);
    BigDecimal getTotalUserBalance();
    Card getCardEntityById(Long cardId);
    Card getCardEntityByNumber(String cardNumber);
    boolean isCardOwner(Long cardId, Long userId);
    List<Card> getUserActiveCards();
    void updateCardBalance(Card card, BigDecimal amount);
    CardResponse convertToResponse(Card card);
}
