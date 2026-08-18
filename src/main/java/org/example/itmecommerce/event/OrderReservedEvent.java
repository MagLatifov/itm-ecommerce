package org.example.itmecommerce.event;

import java.math.BigDecimal;
import java.time.LocalDateTime;

//Событие: заказ создан и товар зарезервирован
//Данное событие используется:
// Уведомление других сервисов о новом заказе
public record OrderReservedEvent(
        Long orderId,
        Long productId,
        Integer quantity,
        BigDecimal totalPrice,
        LocalDateTime createdAt
) {

    public OrderReservedEvent(Long orderId, Long productId, Integer quantity) {
        this(orderId, productId, quantity, null, LocalDateTime.now());
    }

}
