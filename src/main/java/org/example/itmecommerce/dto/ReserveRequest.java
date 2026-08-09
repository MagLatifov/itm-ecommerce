package org.example.itmecommerce.dto;

//Dto для резервирование товара
//Указываем product ID товара и кол-во товара зарезервировано

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record ReserveRequest(

        @NotNull(message = "ID товара обязателен")
        Long productId,

        @NotNull(message = "Количестов обязательно долэно быть укзано.")
        @Min(value = 1, message = "Количтво должно быть больше нуля.")
        Integer quantity

) {
}
