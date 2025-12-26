package com.example.bankcards.dto;

import com.example.bankcards.entity.Card;
import lombok.Data;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

@Data
public class CardFilterRequest {
    private Card.CardStatus status;
    private Integer page = 0;
    private Integer size = 10;
    private String sortBy = "createdAt";
    private Sort.Direction sortDirection = Sort.Direction.DESC;

    public Pageable toPageable() {
        return PageRequest.of(page, size, Sort.by(sortDirection, sortBy));
    }
}
