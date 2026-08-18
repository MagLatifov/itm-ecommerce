package org.example.itmecommerce.domain;

import org.example.itmecommerce.domain.entity.Order;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тесты для Entity Order.
 */
@DisplayName("Тесты для Order Entity")
class OrderTest {

    @Test
    @DisplayName("Успешное создание заказа через фабричный метод")
    void shouldCreateOrderSuccessfully() {

        //Готовим данные
        Long productId = 1L;
        Integer quantity = 2;
        BigDecimal unitPrice = new BigDecimal("65000.00");

        //Вызываем метод - резервирования
        Order order = Order.createReservation(productId, quantity, unitPrice);

        //Проверяем
        assertNotNull(order, "Заказ должен быть создан, то есть не null");
        assertEquals(productId, order.getProductId(), "ID товара должно совпадать.");
        assertEquals(quantity, order.getQuantity(), "Количество должно совпадать.");
        assertEquals(unitPrice, order.getUnitPrice(), "Цена за товар должна совпадать.");
        assertEquals(OrderStatus.RESERVED, order.getStatus(), "Статус должен RESERVED.");
        assertNotNull(order.getCreatedAt(), "Дата создания должна быть установлена.");

        // Проверяем метод автоматического расчета totalPrice
        BigDecimal expectedTotalPrice = new BigDecimal("130000.00");
        assertEquals(expectedTotalPrice, order.getTotalPrice(),
                "Итоговая сумма totalPrice должна быть рассчитана автоматически.");

    }

    @Test
    @DisplayName("Выбросить исключение при нулевом количестве.")
    void shouldThrowExceptionWhenQuantityIsZero() {
        BigDecimal currentPrice = new BigDecimal("13000.00");
        assertThrows(IllegalArgumentException.class,
                () -> Order.createReservation(1L, 0, currentPrice));
    }

    @Test
    @DisplayName("Выбросить исключение при отрицательном количестве.")
    void shouldThrowExceptionWhenQuantityIsNegative() {
        BigDecimal currentPrice = new BigDecimal("13000.00");
        assertThrows(IllegalArgumentException.class,
                () -> Order.createReservation(1L, -2, currentPrice));
    }

    @Test
    @DisplayName("Выбросить исключение при цене null.")
    void shouldTrowExceptionWhenPriceIsNull() {
        assertThrows(IllegalArgumentException.class,
                () -> Order.createReservation(1L, 4, null));
    }

    @Test
    @DisplayName("Выбросить исключение при отрицательной цене.")
    void shouldTrowExceptionWhenPriceIsNegative() {
        BigDecimal currentPrice = new BigDecimal("-1000.00");
        assertThrows(IllegalArgumentException.class,
                () -> Order.createReservation(1L, 4, currentPrice));
    }

    @Test
    @DisplayName("Метод changeStatus() изменяет статус заказа.")
    void shouldChangeStatusSuccessfully() {
        BigDecimal currentPrice = new BigDecimal("1000.00");
        Order order = Order.createReservation(2L, 1, currentPrice);
        assertEquals(OrderStatus.RESERVED, order.getStatus());

        //Вызываем метод
        order.changeStatus(OrderStatus.PAID);

        //Проверяем
        assertEquals(OrderStatus.PAID, order.getStatus());

    }

}
