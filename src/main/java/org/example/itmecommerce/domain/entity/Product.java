package org.example.itmecommerce.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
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

    @Version
    private Long version;

    //Созддадим приватный конструктор
    private Product(String name, Integer availableQuantity, BigDecimal price) {
        this.name = name;
        this.availableQuantity = availableQuantity;
        this.reservedQuantity = 0;
        this.price = price;
    }

    //Создание объекта данного класса идет через статичный фабричный метод
    public static Product createProduct(String name, Integer availableQuantity, BigDecimal price) {

        if (availableQuantity == null || availableQuantity <= 0) {
            throw new IllegalArgumentException("Количестов доступных единиц товара, не может быть отрицательно или нуль.");
        }

        if (price == null || price.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Цена не может быть отрицательноый..");
        }

        return new Product(name, availableQuantity, price);
    }

    //Внедряем некоторую логику сюда, чтоб не делать это в сервисе

    //Проверяем кол-во заказываемого товара с тем, что у нас есть фактически
    // Если заказываемого больше, то выкидываем исключение
    public void reserve(int quantity) {
        if (this.availableQuantity < quantity) {
            throw new IllegalStateException("Количество quantity превышает имеющейся в наличии.");
        }
        this.availableQuantity -= quantity;
        this.reservedQuantity += quantity;
    }

    //После подтведждения оплаты списываем со с остатков
    public void confirmPayment(int quantity) {
        if (this.reservedQuantity < quantity) {
            throw new IllegalStateException("Ошибка состояния резеравов.");
        }
        this.reservedQuantity -= quantity;
    }

    //Здесь происходит возврат с резерва в фактическое жоступное количество
    public void releaseReserve(int quantity) {
        this.availableQuantity += quantity;
        this.reservedQuantity -= quantity;
    }

}
