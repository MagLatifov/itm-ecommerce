package org.example.itmecommerce.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * DTO для создания нвого товара
 */
public record CreateProductRequest(
        @NotBlank(message = "Наименование товара обязательна")
        @Size(min = 1, max = 255, message = "Наименование должно быть от 1 до 255 симовлов.")
        String name,

        @NotNull(message = "Количество должно быть указано обязательно.")
        @Min(value = 0, message = "Количесто не может быть отрицательным.")
        Integer availableQuantity,

        @NotNull(message = "Цена обязательна")
        @DecimalMin(value = "0.01", message = "Цена должна быть больше 0.")
        BigDecimal price
) {
}
