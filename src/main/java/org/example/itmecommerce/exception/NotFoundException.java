package org.example.itmecommerce.exception;

//Исключение герерируется при "Ресурс не найден"
// HTTP Status: 404 Not Found

public class NotFoundException extends BusinessException {

    public NotFoundException(String message) {
        super(message, "NOT_FOUND");
    }

    public NotFoundException(String message, String errorCode) {
        super(message, errorCode);
    }
}
