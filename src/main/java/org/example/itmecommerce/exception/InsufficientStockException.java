package org.example.itmecommerce.exception;

import lombok.Getter;

// Исключение возникает, когда недостаточно товара на складе, для резервирования

@Getter
public class InsufficientStockException extends BusinessException {

    private final Integer availableQuantity;

    public InsufficientStockException(String message) {
        super(message, "INSUFFICIENT_STOCK");
        this.availableQuantity = null;
    }

    public InsufficientStockException(String message, Integer availableQuantity) {
        super(message, "INSUFFICIENT_STOCK");
        this.availableQuantity = availableQuantity;
    }
}
