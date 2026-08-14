package org.example.itmecommerce.exception;

import lombok.Getter;

//Базовое ислючение, для многих исключений бизнес-логики
//Все пользовательские ислючения будем наледовать от нее
@Getter
public abstract class BusinessException extends RuntimeException {

    private final String errorCode;

    protected BusinessException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
    }

    protected BusinessException(String message, String errorCode, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }

}
