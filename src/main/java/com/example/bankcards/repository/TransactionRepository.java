package com.example.bankcards.repository;

import com.example.bankcards.entity.Transaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    // Найти транзакцию по уникальному ID
    Optional<Transaction> findByTransactionId(String transactionId);

    // Найти все транзакции по карте-отправителю
    Page<Transaction> findByFromCardId(Long fromCardId, Pageable pageable);

    // Найти все транзакции по карте-получателю
    Page<Transaction> findByToCardId(Long toCardId, Pageable pageable);

    // Найти все транзакции пользователя (как отправителя)
    @Query("SELECT t FROM Transaction t WHERE t.fromCard.owner.id = :userId")
    Page<Transaction> findByUserId(@Param("userId") Long userId, Pageable pageable);

    // Найти все транзакции между двумя картами
    List<Transaction> findByFromCardIdAndToCardId(Long fromCardId, Long toCardId);

    // Найти транзакции по статусу
    Page<Transaction> findByStatus(Transaction.TransactionStatus status, Pageable pageable);

    // Найти транзакции за период времени
    @Query("SELECT t FROM Transaction t WHERE t.createdAt BETWEEN :startDate AND :endDate")
    Page<Transaction> findByDateRange(
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate,
        Pageable pageable);

    // Получить сумму всех переводов пользователя за период
    @Query("SELECT SUM(t.amount) FROM Transaction t " +
           "WHERE t.fromCard.owner.id = :userId " +
           "AND t.createdAt BETWEEN :startDate AND :endDate " +
           "AND t.status = 'COMPLETED'")
    Optional<Double> getTotalTransferredAmount(
        @Param("userId") Long userId,
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate);

    // Найти транзакции пользователя с фильтрацией
    @Query("SELECT t FROM Transaction t WHERE " +
           "(t.fromCard.owner.id = :userId OR t.toCard.owner.id = :userId) " +
           "AND (:status IS NULL OR t.status = :status) " +
           "ORDER BY t.createdAt DESC")
    Page<Transaction> findUserTransactionsWithFilters(
        @Param("userId") Long userId,
        @Param("status") Transaction.TransactionStatus status,
        Pageable pageable);
}
