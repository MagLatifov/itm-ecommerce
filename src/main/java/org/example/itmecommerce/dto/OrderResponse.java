package org.example.itmecommerce.dto;

//Ответ возаращается в виде информации о заказе
// Возвращается клиенту после того как он зарезервировал товар, после оплаты или там отмены

import org.example.itmecommerce.domain.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record OrderResponse(
        Long id,
        Long productId,
        Integer quantity,
        BigDecimal unitPrice, // Зафиксированная цена
        BigDecimal totalPrice,
        OrderStatus status,
        LocalDateTime createdAt
) {
}