package ru.sidorenko.crmsystem.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ru.sidorenko.crmsystem.entity.Transaction;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    @Override
    @Query("SELECT t FROM Transaction t JOIN FETCH t.seller")
    List<Transaction> findAll();

    @Override
    @Query("SELECT t FROM Transaction t JOIN FETCH t.seller WHERE t.id = :id")
    Optional<Transaction> findById(@Param("id") Long id);

    @Query("SELECT t FROM Transaction t JOIN FETCH t.seller WHERE t.seller.id = :sellerId")
    List<Transaction> findBySellerId(@Param("sellerId") Long sellerId);

    @Query("""
        SELECT t FROM Transaction t JOIN FETCH t.seller
        WHERE t.seller.id = :sellerId
        AND t.transactionDate BETWEEN :from AND :to
    """)
    List<Transaction> findBySellerIdAndTransactionDateBetween(
            @Param("sellerId") Long sellerId,
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to
    );
}