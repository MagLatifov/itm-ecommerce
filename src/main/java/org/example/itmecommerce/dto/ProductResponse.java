package org.example.itmecommerce.dto;

// Ответ с информацией о товаре

import java.math.BigDecimal;

public record ProductResponse(
        Long id,
        String name,
        Integer availableQuantity,
        Integer reservedQuantity,
        BigDecimal price
) {
}
