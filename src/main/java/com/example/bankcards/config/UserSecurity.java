package com.example.bankcards.config;

import com.example.bankcards.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component("userSecurity")
@RequiredArgsConstructor
public class UserSecurity {

    private final UserService userService;

    public boolean isCurrentUser(Long userId) {
        try {
            Long currentUserId = userService.getCurrentUser().getId();
            return currentUserId.equals(userId);
        } catch (Exception e) {
            return false;
        }
    }
}
