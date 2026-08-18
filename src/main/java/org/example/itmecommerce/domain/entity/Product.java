package org.example.itmecommerce.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Table(name = "products")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED) // Для Hibernate
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "available_quantity", nullable = false)
    private Integer availableQuantity;

    @Column(name = "reserved_quantity", nullable = false)
    private Integer reservedQuantity;

    @Column(name = "price", nullable = false, precision = 19, scale = 2)
    private BigDecimal price;

    //Создадим приватный конструктор
    private Product(String name, Integer availableQuantity, BigDecimal price) {
        this.name = name;
        this.availableQuantity = availableQuantity;
        this.reservedQuantity = 0;
        this.price = price;
    }

    //Создание объекта данного класса идет через статичный фабричный метод
    public static Product createProduct(String name, Integer availableQuantity, BigDecimal price) {

        // Проверка названия (обязательное)
        validateName(name);

        // Проверка количества
        validateQuantity(availableQuantity);

        //Проверка цены (обязательна)
        validatePrice(price);

        //Создаем непосредственно объект, после всех проверок
        return new Product(name, availableQuantity, price);
    }

    /**
     * Проверка корректности названия товара.
     */
    private static void validateName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Название товара не может быть пустым");
        }

        if (name.length() > 255) {
            throw new IllegalArgumentException("Название товара не может быть длиннее 255 символов");
        }
    }

    /**
     * Проверка корректности количества товара.
     * Не может быть null и меньше нуля
     */
    private static void validateQuantity(Integer quantity) {
        if (quantity == null || quantity < 0) {
            throw new IllegalArgumentException("Количестов товара не может быть null" +
                    " или отрицательным: " + quantity);
        }
    }

    /**
     * Проверка корректности цены товара.
     */
    private static void validatePrice(BigDecimal price) {
        if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Цена товара не может быть null " +
                    "и она должна быть больше нуля: " + price);
        }

        if (price.remainder(new BigDecimal("0.01")).compareTo(BigDecimal.ZERO) != 0) {
            throw new IllegalArgumentException("Цена не может иметь больше 2-х знаков после запятой: " + price);
        }
    }

    //Проверяем, есть ли в наличии товар
    public boolean isInStock() {
        return this.availableQuantity > 0;
    }

    //Получаем общее количество товара (доступное + зарезервированное)
    // Нужна для аналитики
    public Integer getTotalQuantity() {
        return this.availableQuantity + this.reservedQuantity;
    }

    //Проверка достаточно ли товара для резервирования.
    //Используем для валидации, перед выполнением атомарного UPDATE
    public boolean hasEnoughStock(int quantity) {
        return this.availableQuantity >= quantity;
    }

    //Проверка, есть ли товар вообще на складе, не закончился
    public boolean isOutOfStock() {
        return this.availableQuantity == 0 && this.reservedQuantity == 0;
    }

}
