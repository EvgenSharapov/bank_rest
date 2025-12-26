package com.example.bankcards.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class TransferRequest {
    @NotBlank(message = "From card number is required")
    @Size(min = 16, max = 19, message = "Card number must be between 16 and 19 digits")
    private String fromCardNumber;

    @NotBlank(message = "To card number is required")
    @Size(min = 16, max = 19, message = "Card number must be between 16 and 19 digits")
    private String toCardNumber;

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
    private BigDecimal amount;

    private String description;
}
