package org.example.itmecommerce.event;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// Событие: Заказ оплачен
// Уведомление службы доставки и т.д.
public record OrderPaidEvent(
        Long orderId,
        BigDecimal amount,
        LocalDateTime paidAt
) {

    public OrderPaidEvent(Long orderId, BigDecimal amount) {
        this(orderId, amount, LocalDateTime.now());
    }

}
