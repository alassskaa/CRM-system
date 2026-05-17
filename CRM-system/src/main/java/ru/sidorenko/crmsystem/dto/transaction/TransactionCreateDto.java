package ru.sidorenko.crmsystem.dto.transaction;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import ru.sidorenko.crmsystem.entity.PaymentType;

import java.math.BigDecimal;

public record TransactionCreateDto(
        @NotNull(message = "ID продавца обязателен")
        Long sellerId,

        @NotNull(message = "Сумма обязательна")
        @DecimalMin(value = "0.01", message = "Сумма должна быть больше нуля")
        @Digits(integer = 17, fraction = 2, message = "Некорректный формат суммы")
        BigDecimal amount,

        @NotNull(message = "Тип оплаты не может быть пустым")
        PaymentType paymentType
) {}