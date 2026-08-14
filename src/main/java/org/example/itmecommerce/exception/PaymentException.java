package org.example.itmecommerce.exception;

//Исключение, связанное с оплатой заказа
// Это может быть связано с платехным шлюзом (ощибка, таймаут, .... )
public class PaymentException extends BusinessException {

    public PaymentException(String message) {
        super(message, "PAYMENT_ERROR");
    }

    public PaymentException(String message, String errorCode) {
        super(message, errorCode);
    }

    public PaymentException(String message, Throwable cause) {
        super(message, "PAYMENT_ERROR", cause);
    }
}
