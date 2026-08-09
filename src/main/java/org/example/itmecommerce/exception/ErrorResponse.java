package org.example.itmecommerce.exception;

//Dto для ошибки

import java.util.List;

public record ErrorResponse(
        int status,
        String message,
        List<String> errors
) {
}
