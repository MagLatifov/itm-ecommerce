package org.example.itmecommerce.exception;

//Dto для ошибки

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDateTime;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL) // Здесь гововрим, чтоб не при сериализации в JSON поля с NULL не попадали
public record ErrorResponse(
        LocalDateTime timestamp,
        int status,
        String error,
        String message,
        String errorCode,
        String path,
        Integer availableQuantity, // Нужно для ошибки InsufficientStockException нехватает кол-во товара
        List<String> validationErrors //Ошибки валидации
) {
}
