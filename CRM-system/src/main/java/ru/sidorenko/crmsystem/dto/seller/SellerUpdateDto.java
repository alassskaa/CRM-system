package ru.sidorenko.crmsystem.dto.seller;

import jakarta.validation.constraints.Size;

public record SellerUpdateDto(
        @Size(max = 255, message = "Имя не должно превышать 255 символов")
        String name,

        @Size(max = 255, message = "Контактная информация не должна превышать 255 символов")
        String contactInfo
) {}