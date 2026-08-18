package org.example.itmecommerce.service.expiration;

import org.example.itmecommerce.domain.OrderStatus;
import org.example.itmecommerce.domain.entity.Order;
import org.example.itmecommerce.event.OrderExpiredEvent;
import org.example.itmecommerce.repository.OrderRepository;
import org.example.itmecommerce.repository.ProductRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Тесты для класса OrderExpirationCommandService
 */
@ExtendWith(MockitoExtension.class)
class OrderExpirationCommandServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    @InjectMocks
    private OrderExpirationCommandService commandService;

    @Test
    @DisplayName("Отменяем просроченный заказ.")
    void shouldCancelExpiredOrderSuccessfully() {

        Long orderId = 1L;
        Long productId = 2L;
        int quantity = 3;
        BigDecimal productPrice = new BigDecimal("3500.00");

        Order order = Order.createReservation(productId, quantity, productPrice);
        ReflectionTestUtils.setField(order, "id", orderId);

        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));
        when(productRepository.releaseReservationProduct(productId, quantity)).thenReturn(1);

        //Вызываем метод сервиса
        boolean result = commandService.cancelExpiredOrder(orderId);

        //Что должен вернуть
        assertTrue(result, "Здесь должно вернуться True.");

        //Должен поменяться статус у заказа
        assertEquals(OrderStatus.EXPIRED, order.getStatus());

        //Проверяем вызовы
        verify(orderRepository).findById(orderId);
        verify(productRepository).releaseReservationProduct(productId, quantity);
        verify(orderRepository).save(order);

        //Проверяем публикацию события
        ArgumentCaptor<OrderExpiredEvent> eventCaptor = ArgumentCaptor.forClass(OrderExpiredEvent.class);
        verify(eventPublisher).publishEvent(eventCaptor.capture());

        OrderExpiredEvent event = eventCaptor.getValue();
        assertEquals(orderId, event.orderId());

    }

    @Test
    @DisplayName("Возвращаем false, когда заказ не найде.")
    void shouldReturnFalseWhenOrderNotFound() {

        Long orderId = 99L;

        when(orderRepository.findById(orderId)).thenReturn(Optional.empty());

        boolean result = commandService.cancelExpiredOrder(orderId);

        assertFalse(result, "Здесь должен быть False.");

        verify(orderRepository).findById(orderId);
        verify(productRepository, never()).releaseReservationProduct(anyLong(), anyInt());
        verify(eventPublisher, never()).publishEvent(any());

    }

    @Test
    @DisplayName("Возвращаем False, когда заказ уже не в статусе RESERVED.")
    void shouldReturnFalseWhenOrderAlreadyProcessed() {

        Long orderId = 1L;
        Long productId = 2L;
        int quantity = 3;
        BigDecimal productPrice = new BigDecimal("3500.00");

        Order order = Order.createReservation(productId, quantity, productPrice);
        order.changeStatus(OrderStatus.PAID);

        ReflectionTestUtils.setField(order, "id", orderId);

        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));

        boolean result = commandService.cancelExpiredOrder(orderId);

        assertFalse(result, "Заказ не RESERVED, должен быть False.");
        verify(orderRepository).findById(orderId);
        verify(productRepository, never()).releaseReservationProduct(anyLong(), anyInt());
        verify(eventPublisher, never()).publishEvent(any());

    }

    @Test
    @DisplayName("Тест случая, когда метод releaseReservation вернул 0.")
    void shouldHandleWhenReleaseReservationReturnsZero() {

        Long orderId = 1L;
        Long productId = 2L;
        int quantity = 3;
        BigDecimal productPrice = new BigDecimal("3500.00");

        Order order = Order.createReservation(productId, quantity, productPrice);
        ReflectionTestUtils.setField(order, "id", orderId);

        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));
        when(productRepository.releaseReservationProduct(productId, quantity)).thenReturn(0);

        boolean result = commandService.cancelExpiredOrder(orderId);

        assertFalse(result, "Здесь должно быть False.");

        //Проверяем вызовы методов
        verify(orderRepository).findById(orderId);
        verify(orderRepository, never()).save(order);
        verify(eventPublisher, never()).publishEvent(any());

    }

}
