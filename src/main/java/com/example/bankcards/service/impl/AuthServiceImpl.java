package com.example.bankcards.service.impl;

import com.example.bankcards.dto.request.LoginRequest;
import com.example.bankcards.dto.request.RegisterRequest;
import com.example.bankcards.dto.response.AuthResponse;
import com.example.bankcards.entity.Role;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.AuthenticationException;
import com.example.bankcards.exception.NotFoundException;
import com.example.bankcards.exception.ValidationException;
import com.example.bankcards.repository.RoleRepository;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.service.AuthService;
import com.example.bankcards.security.jwt.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        // Проверка существования пользователя
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new ValidationException.DuplicateDataException("username", request.getUsername());
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ValidationException.DuplicateDataException("email", request.getEmail());
        }

        // Создание пользователя
        User user = User.builder()
            .username(request.getUsername())
            .password(passwordEncoder.encode(request.getPassword()))
            .firstName(request.getFirstName())
            .lastName(request.getLastName())
            .email(request.getEmail())
            .phone(request.getPhone())
            .enabled(true)
            .accountNonExpired(true)
            .accountNonLocked(true)
            .credentialsNonExpired(true)
            .build();

        // Назначение роли USER по умолчанию
        Role userRole = roleRepository.findByName(Role.RoleName.ROLE_USER)
            .orElseThrow(() -> new NotFoundException.RoleNotFoundException("ROLE_USER"));

        Set<Role> roles = new HashSet<>();
        roles.add(userRole);
        user.setRoles(roles);

        User savedUser = userRepository.save(user);

        // Генерация JWT токена
        String token = jwtService.generateToken(savedUser);

        return AuthResponse.builder()
            .token(token)
            .username(savedUser.getUsername())
            .email(savedUser.getEmail())
            .fullName(savedUser.getFullName())
            .role("USER")
            .build();
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        try {
        Authentication authentication = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(
                request.getUsername(),
                request.getPassword()
            )
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);

        User user = (User) authentication.getPrincipal();
        String token = jwtService.generateToken(user);

        if (!user.isEnabled()) {
            throw new AuthenticationException.UserDisabledException();
        }

        if (!user.isAccountNonLocked()) {
            throw new AuthenticationException.UserLockedException();
        }

        // Получаем первую роль пользователя
        String role = user.getRoles().stream()
            .findFirst()
            .map(r -> r.getName().name().replace("ROLE_", ""))
            .orElse("USER");

        return AuthResponse.builder()
            .token(token)
            .username(user.getUsername())
            .email(user.getEmail())
            .fullName(user.getFullName())
            .role(role)
            .build();
        } catch (BadCredentialsException e) {
            throw new AuthenticationException.InvalidCredentialsException();
        }
    }

    @Override
    public void logout(String token) {
        SecurityContextHolder.clearContext();
    }
}
