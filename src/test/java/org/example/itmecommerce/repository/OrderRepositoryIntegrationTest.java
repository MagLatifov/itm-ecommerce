package org.example.itmecommerce.repository;

import org.example.itmecommerce.BaseIntegrationTest;
import org.example.itmecommerce.domain.OrderStatus;
import org.example.itmecommerce.domain.entity.Order;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Интеграционные тесты для Order Repository
 */
@DisplayName("Интеграционные тесты Order Repository")
class OrderRepositoryIntegrationTest extends BaseIntegrationTest {

    @Autowired
    private OrderRepository orderRepository;

    @Test
    @DisplayName("Находим просроченные заказы, используем пагинацию")
    @Transactional
    void shouldFindExpiredReservationsWithPagination() {

        LocalDateTime now = LocalDateTime.now();

        //Создаем заказы, с различным временем создания
        Order oldOrderOne = Order.createReservation(1L, 3, new BigDecimal("300.00"));
        ReflectionTestUtils.setField(oldOrderOne, "createdAt", now.minusMinutes(45));

        Order oldOrderTwo = Order.createReservation(3L, 5, new BigDecimal("500.00"));
        ReflectionTestUtils.setField(oldOrderTwo, "createdAt", now.minusMinutes(30));

        Order borderLineOrder = Order.createReservation(5L, 2, new BigDecimal("800.00"));
        ReflectionTestUtils.setField(borderLineOrder, "createdAt", now.minusMinutes(15));

        Order recentOrderOne = Order.createReservation(8L, 1, new BigDecimal("1800.00"));
        Order recentOrderTwo = Order.createReservation(10L, 4, new BigDecimal("2500.00"));

        orderRepository.save(oldOrderOne);
        orderRepository.save(oldOrderTwo);
        orderRepository.save(borderLineOrder);
        orderRepository.save(recentOrderOne);
        orderRepository.save(recentOrderTwo);

        orderRepository.flush();

        //Находим заказы которые старше 15 минут
        LocalDateTime threshold = now.minusMinutes(15);
        var pageable = PageRequest.of(0, 10);

        //Вызываем метод
        List<Order> expiredOrders = orderRepository.findExpiredReservationsWithPagination(
                OrderStatus.RESERVED,
                threshold,
                pageable
        );

        //Проверяем результат работы, должны вернуть все заказы
        assertEquals(2, expiredOrders.size(), "Должно быть все записи: 2");

        //Проверяем, заказ у которого ровно минус 15 минут, не попадает в список
        assertTrue(expiredOrders.stream()
                .noneMatch(o -> o.getId().equals(borderLineOrder.getId())),
                "Ордер borderLineOrder не должен попасть в выборку.");

        //Проверяем, что новые заказа не попали в список
        assertTrue(expiredOrders.stream()
                .noneMatch(o -> o.getId().equals(recentOrderOne.getId()))
                , "Новый ордер recentOrderOne не должен попасть в список.");
        assertTrue(expiredOrders.stream()
                        .noneMatch(o -> o.getId().equals(recentOrderTwo.getId()))
                , "Новый ордер recentOrderTwo не должен попасть в список.");

        //Проверяем сортировку, самый старый должен быть первым
        assertEquals(oldOrderOne.getId(), expiredOrders.get(0).getId()
                , "Самый старый заказа должен быть первым oldOrderOne.");
        assertEquals(oldOrderTwo.getId(), expiredOrders.get(1).getId()
                , "Заказ oldOrderTwo должен быть вторым.");

        //Проверяем, что createdAt отсортирован по возрастанию
        assertTrue(expiredOrders.get(0).getCreatedAt().isBefore(expiredOrders.get(1).getCreatedAt())
                , "Заказы должны быть отсортированы по возрастанию createdAt.");

    }

    @Test
    @DisplayName("Метод findByIdAndStatus, находит заказ с правильным статусом.")
    @Transactional
    void shouldFindOrderByIdAndStatus() {

        Order reservedOrder = Order.createReservation(3L, 5, new BigDecimal("300.00"));
        Order paidOrder = Order.createReservation(5L, 2, new BigDecimal("500.00"));
        paidOrder.changeStatus(OrderStatus.PAID);

        orderRepository.save(reservedOrder);
        orderRepository.save(paidOrder);

        //Делаем проверку
        assertTrue(orderRepository.findByIdAndStatus(reservedOrder.getId(), OrderStatus.RESERVED).isPresent());
        assertTrue(orderRepository.findByIdAndStatus(paidOrder.getId(), OrderStatus.PAID).isPresent());
        assertFalse(orderRepository.findByIdAndStatus(paidOrder.getId(), OrderStatus.RESERVED).isPresent());

    }

    @Test
    @DisplayName("Метод countByStatus, подсчет количестов заказов в определенном статусе.")
    @Transactional
    void shouldCountOrdersByStatus() {

        orderRepository.save(Order.createReservation(1L, 1, new BigDecimal("100.00")));
        orderRepository.save(Order.createReservation(5L, 4, new BigDecimal("100.00")));

        Order paidOrder = Order.createReservation(5L, 2, new BigDecimal("100.00"));
        paidOrder.changeStatus(OrderStatus.PAID);
        orderRepository.save(paidOrder);

        //Теперь проверяем
        assertEquals(2, orderRepository.countByStatus(OrderStatus.RESERVED));
        assertEquals(1, orderRepository.countByStatus(OrderStatus.PAID));
        assertEquals(0, orderRepository.countByStatus(OrderStatus.CANCELLED));

    }

}
