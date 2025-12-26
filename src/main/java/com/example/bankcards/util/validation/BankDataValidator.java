package com.example.bankcards.util.validation;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.regex.Pattern;

@Component
public class BankDataValidator {

    private static final Pattern EMAIL_PATTERN =
        Pattern.compile("^[A-Za-z0-9+_.-]+@(.+)$");

    private static final Pattern PHONE_PATTERN =
        Pattern.compile("^\\+?[1-9]\\d{1,14}$");

    public boolean validateEmail(String email) {
        return email != null && EMAIL_PATTERN.matcher(email).matches();
    }

    public boolean validatePhone(String phone) {
        return phone != null && PHONE_PATTERN.matcher(phone).matches();
    }

    public boolean validateAmount(BigDecimal amount) {
        return amount != null &&
               amount.compareTo(BigDecimal.ZERO) > 0 &&
               amount.scale() <= 2;
    }

    public boolean validateTransactionAmount(BigDecimal amount, BigDecimal limit) {
        return validateAmount(amount) &&
               amount.compareTo(limit) <= 0;
    }
}
