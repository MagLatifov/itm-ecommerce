package org.example.itmecommerce.event;

import java.time.LocalDateTime;

//Событие: Заказа отменен, то есть возврат товара на склад
public record OrderCancelledEvent(
        Long orderId,
        String reason,
        LocalDateTime cancelledAt
) {

    public OrderCancelledEvent(Long orderId, String reason) {
        this(orderId, reason, LocalDateTime.now());
    }

}
