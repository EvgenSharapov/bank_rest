package com.example.bankcards.security.util;

import com.example.bankcards.entity.User;
import com.example.bankcards.exception.AuthenticationException;
import com.example.bankcards.exception.AuthorizationException;
import com.example.bankcards.security.CurrentUserProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class SecurityUtils {

    public static boolean hasRole(String roleName) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }

        return authentication.getAuthorities().stream()
            .anyMatch(grantedAuthority -> grantedAuthority.getAuthority().equals(roleName));
    }

    public static boolean hasAnyRole(String... roleNames) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }

        for (String roleName : roleNames) {
            boolean hasRole = authentication.getAuthorities().stream()
                .anyMatch(grantedAuthority -> grantedAuthority.getAuthority().equals(roleName));
            if (hasRole) {
                return true;
            }
        }

        return false;
    }

    public static void checkRole(String roleName) {
        if (!hasRole(roleName)) {
            throw new AuthorizationException.InsufficientPermissionsException();
        }
    }

    public static void checkAnyRole(String... roleNames) {
        if (!hasAnyRole(roleNames)) {
            throw new AuthorizationException.InsufficientPermissionsException();
        }
    }

    public static String getCurrentUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new AuthenticationException("User not authenticated");
        }
        return authentication.getName();
    }
}
