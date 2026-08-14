package org.example.itmecommerce.event;

//Событие: Заказа отменен, то есть возврат товара на склад
public record OrderCancelledEvent(
        Long orderId,
        String reason
) {
}
