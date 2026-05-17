package ru.sidorenko.crmsystem.dto.seller;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SellerCreateDto(
        @NotBlank(message = "Имя не должно быть пустым")
        @Size(max = 255, message = "Имя не должно превышать 255 символов")
        String name,

        @NotBlank(message = "Необходимы контактные данные")
        @Size(max = 255, message = "Контактная информация не должна превышать 255 символов")
        String contactInfo
) {}