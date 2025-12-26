package com.example.bankcards.dto.request;

import com.example.bankcards.entity.Card;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CardStatusRequest {
    @NotNull(message = "Status is required")
    private Card.CardStatus status;

    private String reason;
}
