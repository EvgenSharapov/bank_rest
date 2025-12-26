package com.example.bankcards.service;

import com.example.bankcards.dto.request.UpdateUserRequest;
import com.example.bankcards.dto.response.UserResponse;
import com.example.bankcards.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface UserService {

    /**
     * Получить информацию о текущем пользователе
     */
    UserResponse getCurrentUserInfo();

    /**
     * Получить пользователя по ID (только для ADMIN или себя)
     */
    User getUserById(Long id);

    /**
     * Получить пользователя по username (только для ADMIN или себя)
     */
    User getUserByUsername(String username);

    /**
     * Получить пользователя по email (только для ADMIN или себя)
     */
    User getUserByEmail(String email);

    /**
     * Получить всех пользователей (только для ADMIN)
     */
    Page<UserResponse> getAllUsers(Pageable pageable);

    /**
     * Обновить информацию о пользователе
     * @param request DTO с данными для обновления
     * @return обновленный пользователь в виде DTO
     */
    UserResponse updateUser(UpdateUserRequest request);

    /**
     * Удалить пользователя (только для ADMIN или себя)
     */
    void deleteUser(Long id);

    /**
     * Изменить пароль текущего пользователя
     */
    void changePassword(String oldPassword, String newPassword);

    /**
     * Проверить существование пользователя по username
     */
//    boolean existsByUsername(String username);

    /**
     * Проверить существование пользователя по email
     */
//    boolean existsByEmail(String email);

    /**
     * Создать нового пользователя (для регистрации или ADMIN)
     */
    User createUser(User user);

    /**
     * Блокировать/разблокировать пользователя (только для ADMIN)
     */
//    User toggleUserStatus(Long userId, boolean enabled);
}
