package com.example.bankcards.service.impl;

import com.example.bankcards.dto.request.UpdateUserRequest;
import com.example.bankcards.dto.response.UserResponse;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.AuthorizationException;
import com.example.bankcards.exception.NotFoundException;
import com.example.bankcards.exception.ValidationException;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.security.CurrentUserProvider;
import com.example.bankcards.security.util.SecurityUtils;
import com.example.bankcards.service.UserService;
import com.example.bankcards.util.validation.PasswordValidator;
import com.example.bankcards.util.validation.UserValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final CurrentUserProvider currentUserProvider;
    private final UserValidator userValidator;
    private final PasswordValidator passwordValidator;

    @Override
    public UserResponse getCurrentUserInfo() {
        User user = currentUserProvider.getCurrentUser();
        return convertToResponse(user);
    }

    @Override
    @Transactional(readOnly = true)
    public User getUserById(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }
        return userRepository.findByIdWithRoles(id)
            .orElseThrow(() -> new NotFoundException.UserNotFoundException(id));
    }

    @Override
    @Transactional(readOnly = true)
    public User getUserByUsername(String username) {
        if (!StringUtils.hasText(username)) {
            throw new IllegalArgumentException("Username cannot be empty");
        }
        return userRepository.findByUsernameWithRoles(username)
            .orElseThrow(() -> new NotFoundException.UserNotFoundException(username));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<UserResponse> getAllUsers(Pageable pageable) {
        SecurityUtils.checkRole("ROLE_ADMIN");

        return userRepository.findAll(pageable)
            .map(this::convertToResponse);
    }

    @Override
    @Transactional
    public UserResponse updateUser(UpdateUserRequest request) {
        User currentUser = currentUserProvider.getCurrentUser();

        // Валидация запроса
        userValidator.validateUpdateRequest(request);

        // Проверка прав
        if (!hasUpdatePermission(currentUser, request.getId())) {
            throw new AuthorizationException.InsufficientPermissionsException();
        }

        // Получение пользователя
        User existingUser = getUserById(request.getId());

        // Обновление полей
        updateUserFields(existingUser, request);

        User updatedUser = userRepository.save(existingUser);
        log.info("User updated: {}", updatedUser.getUsername());

        return convertToResponse(updatedUser);
    }

    @Override
    @Transactional
    public void deleteUser(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }

        User currentUser = currentUserProvider.getCurrentUser();

        if (!currentUser.getId().equals(id) &&
            !SecurityUtils.hasRole("ROLE_ADMIN")) {
            throw new AuthorizationException.InsufficientPermissionsException();
        }

        User user = getUserById(id);
        userValidator.validateForDeletion(user, currentUser);

        userRepository.delete(user);
        log.info("User deleted: {} by {}", user.getUsername(), currentUser.getUsername());
    }

    @Override
    @Transactional
    public void changePassword(String oldPassword, String newPassword) {
        User user = currentUserProvider.getCurrentUser();

        passwordValidator.validatePasswordChange(oldPassword, newPassword, user.getPassword());
        passwordValidator.validateOldPassword(oldPassword, user.getPassword(), passwordEncoder);

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        log.info("Password changed for user: {}", user.getUsername());
    }

    @Override
    @Transactional(readOnly = true)
    public User getUserByEmail(String email) {
        userValidator.validateEmail(email);
        return userRepository.findByEmail(email)
            .orElseThrow(() -> new NotFoundException("User not found with email: " + email));
    }

    @Override
    @Transactional
    public User createUser(User user) {
        // Проверка прав - только ADMIN может создавать пользователей
        SecurityUtils.checkRole("ROLE_ADMIN");

        // Валидация входных данных
        userValidator.validateForCreation(user);

        userValidator.checkUsernameUniqueness(
            user.getUsername(),
            userRepository.existsByUsername(user.getUsername())
        );

        userValidator.checkEmailUniqueness(
            user.getEmail(),
            userRepository.existsByEmail(user.getEmail())
        );

        // Валидация пароля
        passwordValidator.validatePasswordForCreation(user.getPassword());

        // Шифрование пароля
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        // Установка дефолтных значений
        user.setEnabled(true);
        user.setAccountNonExpired(true);
        user.setAccountNonLocked(true);
        user.setCredentialsNonExpired(true);

        User savedUser = userRepository.save(user);
        log.info("User created by admin: {}", savedUser.getUsername());

        return savedUser;
    }

    private UserResponse convertToResponse(User user) {
        return UserResponse.builder()
            .id(user.getId())
            .username(user.getUsername())
            .firstName(user.getFirstName())
            .lastName(user.getLastName())
            .email(user.getEmail())
            .phone(user.getPhone())
            .fullName(user.getFullName())
            .enabled(user.isEnabled())
            .createdAt(user.getCreatedAt())
            .updatedAt(user.getUpdatedAt())
            .build();
    }

    private boolean hasUpdatePermission(User currentUser, Long targetUserId) {
        return currentUser.getId().equals(targetUserId) ||
               SecurityUtils.hasRole("ROLE_ADMIN");
    }

    private void updateUserFields(User user, UpdateUserRequest request) {
        if (StringUtils.hasText(request.getFirstName())) {
            user.setFirstName(request.getFirstName().trim());
        }

        if (StringUtils.hasText(request.getLastName())) {
            user.setLastName(request.getLastName().trim());
        }

        if (StringUtils.hasText(request.getEmail()) &&
            !request.getEmail().equals(user.getEmail())) {

            userValidator.checkEmailUniqueness(
                request.getEmail(),
                userRepository.existsByEmail(request.getEmail())
            );
            user.setEmail(request.getEmail().trim());
        }

        if (StringUtils.hasText(request.getPhone())) {
            user.setPhone(request.getPhone().trim());
        }
    }
}
