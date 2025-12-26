package com.example.bankcards.repository;

import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface CardRepository extends JpaRepository<Card, Long> {

    // Поиск по зашифрованному номеру через хэш
    Optional<Card> findByCardNumberHash(String cardNumberHash);

    // Найти все карты пользователя с пагинацией
    Page<Card> findByOwnerId(Long ownerId, Pageable pageable);

    // Найти все карты пользователя по статусу с пагинацией
    Page<Card> findByOwnerIdAndStatus(Long ownerId, Card.CardStatus status, Pageable pageable);

    // Найти все активные карты пользователя
    List<Card> findByOwnerIdAndStatus(Long ownerId, Card.CardStatus status);

    // Найти карту по номеру и владельцу
    Optional<Card> findByCardNumberHashAndOwnerId(String cardNumberHash, Long ownerId);

    // Проверить существование карты по хэшу номера
    Boolean existsByCardNumberHash(String cardNumberHash);

    // Поиск карт с истекающим сроком действия
    @Query("SELECT c FROM Card c WHERE c.expirationDate BETWEEN :startDate AND :endDate AND c.status = 'ACTIVE'")
    List<Card> findCardsExpiringSoon(@Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate);

    // Найти карты по маске номера (последние 4 цифры)
    @Query("SELECT c FROM Card c WHERE c.cardNumberMasked LIKE %:lastDigits")
    List<Card> findByLastDigits(@Param("lastDigits") String lastDigits);

    // Обновление баланса карты
    @Query("UPDATE Card c SET c.balance = c.balance + :amount WHERE c.id = :cardId")
    void updateBalance(@Param("cardId") Long cardId, @Param("amount") BigDecimal amount);

    // Получить общий баланс всех карт пользователя
    @Query("SELECT SUM(c.balance) FROM Card c WHERE c.owner.id = :userId AND c.status = 'ACTIVE'")
    Optional<BigDecimal> getTotalBalanceByUserId(@Param("userId") Long userId);

    // Найти карту по ID и владельцу (для проверки принадлежности)
    Optional<Card> findByIdAndOwnerId(Long id, Long ownerId);

    // Найти все карты с определенным статусом (для админа)
    Page<Card> findByStatus(Card.CardStatus status, Pageable pageable);

    // Поиск карт по владельцу и статусу с пагинацией и сортировкой
    @Query("SELECT c FROM Card c WHERE c.owner.id = :ownerId " +
           "AND (:status IS NULL OR c.status = :status) " +
           "ORDER BY c.createdAt DESC")
    Page<Card> findCardsByOwnerWithFilters(
        @Param("ownerId") Long ownerId,
        @Param("status") Card.CardStatus status,
        Pageable pageable);

    // Найти карты, принадлежащие определенному пользователю
    List<Card> findByOwner(User owner);
}
