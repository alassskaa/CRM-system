package ru.sidorenko.crmsystem.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ru.sidorenko.crmsystem.entity.Seller;
import ru.sidorenko.crmsystem.entity.Transaction;

import java.math.BigDecimal;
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
        SELECT t.seller
        FROM Transaction t
        WHERE t.transactionDate BETWEEN :from AND :to
        GROUP BY t.seller
        ORDER BY SUM(t.amount) DESC
        LIMIT 1
    """)
    Optional<Seller> findMostProductiveSeller(
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to
    );

    @Query("""
        SELECT t.seller
        FROM Transaction t
        WHERE t.transactionDate BETWEEN :from AND :to
        GROUP BY t.seller
        HAVING SUM(t.amount) < :threshold
    """)
    List<Seller> findSellersWithSumLessThan(
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to,
            @Param("threshold") BigDecimal threshold
    );
}