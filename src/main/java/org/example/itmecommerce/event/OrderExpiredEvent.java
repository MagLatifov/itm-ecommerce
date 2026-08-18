package org.example.itmecommerce.event;

import java.time.LocalDateTime;

//Событие: Резерв истек (заказ не оплачен в течении 15 минут)
// Уведомление пользователя, что резерв истек
public record OrderExpiredEvent(
        Long orderId,
        Long productId,
        Integer quantity,
        LocalDateTime expiredAt //Время истечения
) {

    public OrderExpiredEvent(Long orderId) {
        this(orderId, null, null, LocalDateTime.now());
    }

}
