package org.example.itmecommerce.event;

//Событие: заказ создан и товар зарезервирован
//Данное событие используется:
// Уведомление других сервисов о новом заказе
public record OrderReservedEvent(
        Long orderId,
        Long productId,
        Integer quantity
) {
}
