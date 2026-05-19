package ru.sidorenko.crmsystem.dto.transaction;

import ru.sidorenko.crmsystem.dto.seller.SellerShortDto;
import ru.sidorenko.crmsystem.entity.PaymentType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransactionResponseDto(
        Long id,
        SellerShortDto seller,
        BigDecimal amount,
        PaymentType paymentType,
        LocalDateTime transactionDate
) {}