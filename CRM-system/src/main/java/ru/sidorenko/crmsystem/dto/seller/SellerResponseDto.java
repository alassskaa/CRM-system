package ru.sidorenko.crmsystem.dto.seller;

import java.time.LocalDateTime;

public record SellerResponseDto(
        Long id,
        String name,
        String contactInfo,
        LocalDateTime registrationDate
) {}