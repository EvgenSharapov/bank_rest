package com.example.bankcards.dto.response;

import com.example.bankcards.entity.Card;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
public class CardResponse {
    private Long id;
    private String cardNumberMasked;
    private String cardHolder;

    @JsonFormat(pattern = "MM/yy")
    private LocalDate expirationDate;

    private Card.CardStatus status;
    private BigDecimal balance;
    private Long ownerId;
    private String ownerName;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;

    private boolean expired;
    private boolean active;
}
