package org.example.itmecommerce.exception;

import lombok.Getter;
import org.example.itmecommerce.domain.OrderStatus;

//Исключние, связанное с неправильным статусом заказа
// Допустим пользователь пытается оплатить заказа который уже оплачен
// Или отменить заказ, который уже оплачен
@Getter
public class OrderStatusException extends BusinessException {

    private final OrderStatus currentStatus;
    private final OrderStatus expectedStatus;

    public OrderStatusException(String message, OrderStatus currentStatus, OrderStatus expectedStatus) {
        super(message, "INVALID_ORDER_STATUS");
        this.currentStatus = currentStatus;
        this.expectedStatus = expectedStatus;
    }
}
