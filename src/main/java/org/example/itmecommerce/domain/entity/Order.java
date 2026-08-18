package org.example.itmecommerce.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.example.itmecommerce.domain.OrderStatus;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

@Entity
@Table(name = "orders")
@Getter
@AllArgsConstructor
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED) //Нужно для Hibernate
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "product_id", nullable = false)
    private Long productId;

    @Column(name = "quantity", nullable = false)
    private Integer quantity;

    @Column(name = "unit_price", nullable = false, precision = 19, scale = 2)
    private BigDecimal unitPrice;

    @Column(name = "total_price", nullable = false, precision = 19, scale = 2)
    private BigDecimal totalPrice;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 50)
    private OrderStatus status;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    //Делаем приватный конструктор, чтоб создавать объект данного класса через фабричный метод
    private Order(Long productId, Integer quantity, BigDecimal unitPrice, OrderStatus status) {
        this.productId = productId;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.status = status;
        this.createdAt = LocalDateTime.now();

        //Вычисляем итоговую сумму сразу, используем безопасное округление
        this.totalPrice = unitPrice.multiply(BigDecimal.valueOf(quantity))
                .setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Фабричный метод. Который создает заказ в системе.
     * Принимает текущую цену товара из Product и фиксирует ее
     */
    public static Order createReservation(Long productId, Integer quantity, BigDecimal currentProductPrice) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Количество должно быть больше нуля.");
        }

        if (currentProductPrice == null || currentProductPrice.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Некорректная цена товара.");
        }

        return new Order(productId,
                        quantity,
                        currentProductPrice,
                        OrderStatus.RESERVED);

    }

    //Метод, чтоб можно было поменять статус
    public void changeStatus(OrderStatus newStatus) {
        this.status = newStatus;
    }

}
