package ru.sidorenko.crmsystem.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.sidorenko.crmsystem.dto.seller.SellerResponseDto;
import ru.sidorenko.crmsystem.mapper.SellerMapper;
import ru.sidorenko.crmsystem.repository.TransactionRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AnalyticsService {
    private final TransactionRepository transactionRepository;
    private final SellerMapper sellerMapper;

    @Transactional(readOnly = true)
    public SellerResponseDto findMostProductiveSeller(LocalDateTime from, LocalDateTime to) {
        validatePeriod(from, to);
        return transactionRepository.findMostProductiveSeller(from, to)
                .map(sellerMapper::toDto)
                .orElse(null);
    }

    @Transactional(readOnly = true)
    public List<SellerResponseDto> findSellersBelowThreshold(LocalDateTime from, LocalDateTime to, BigDecimal threshold) {
        validatePeriod(from, to);
        return transactionRepository.findSellersWithSumLessThan(from, to, threshold)
                .stream()
                .map(sellerMapper::toDto)
                .toList();
    }

    private void validatePeriod(LocalDateTime from, LocalDateTime to) {
        if (from.isAfter(to)) {
            throw new IllegalArgumentException(
                    "Начало периода должно быть раньше конца");
        }
    }
}