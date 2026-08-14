package org.example.itmecommerce.event;

// Событие: Заказ оплачен
// Уведомление службы достаки и т.д.
public record OrderPaidEvent(
        Long orderId
) {
}
