package org.example.itmecommerce.service.order;


import org.example.itmecommerce.domain.OrderStatus;
import org.example.itmecommerce.domain.entity.Order;
import org.example.itmecommerce.domain.entity.Product;
import org.example.itmecommerce.dto.OrderResponse;
import org.example.itmecommerce.dto.ReserveRequest;
import org.example.itmecommerce.event.OrderReservedEvent;
import org.example.itmecommerce.exception.InsufficientStockException;
import org.example.itmecommerce.exception.NotFoundException;
import org.example.itmecommerce.mapper.OrderMapper;
import org.example.itmecommerce.repository.OrderRepository;
import org.example.itmecommerce.repository.ProductRepository;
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
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Тесты для OrderReservationService.
 */
@ExtendWith(MockitoExtension.class)
class OrderReservationServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private OrderMapper orderMapper;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    @InjectMocks
    private OrderReservationService orderReservationService;

    @Test
    @DisplayName("Тест на успешное резервирование товара")
    void shouldReserveProductSuccessfully() {

        //Готовим данные
        ReserveRequest request = new ReserveRequest(1L, 3);
        Product product = Product.createProduct("Samsung Galaxy A8", 10, new BigDecimal("5600.00"));

        //Имитируем работу с реальной БД, и присваиваем созданному товару ID
        ReflectionTestUtils.setField(product, "id", request.productId());

        Order order = Order.createReservation(request.productId(), request.quantity(), product.getPrice());
        OrderResponse expectedResponse = new OrderResponse(
                1L,
                request.productId(),
                request.quantity(),
                product.getPrice(),
                new BigDecimal("16800.00"),
                OrderStatus.RESERVED,
                order.getCreatedAt()
        );

        //Успешно выполнился атомарно UPDATE
        when(productRepository.reserveProduct(1L, 3)).thenReturn(1);

        //Загружаем инфо о товаре и фиксируем цену
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        //Сохраняем заказ,с имитацией работы с реальной БД, которая генерирует ID
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> {
            Order savedOrder = invocation.getArgument(0);
            ReflectionTestUtils.setField(savedOrder, "id", 1L);
            return savedOrder;
        });

        //Возвращаем результат
        when(orderMapper.toResponse(any(Order.class))).thenReturn(expectedResponse);

        OrderResponse result = orderReservationService.reserveProduct(request);

        assertNotNull(result, "Результат не должен быть null");
        assertEquals(expectedResponse.id(), result.id(), "ID заказа должен совпадать");
        assertEquals(expectedResponse.totalPrice(), result.totalPrice(), "Сумма должна совпадать");

        //Проверяем, что методы в репозитории были вызваны
        verify(productRepository).reserveProduct(1L, 3);
        verify(productRepository).findById(1L);
        verify(orderRepository).save(any(Order.class));
        verify(orderMapper).toResponse(any(Order.class));

        //Проверяем, что событие было опубликовано
        ArgumentCaptor<OrderReservedEvent> eventCaptor = ArgumentCaptor.forClass(OrderReservedEvent.class);
        verify(eventPublisher).publishEvent(eventCaptor.capture());

        OrderReservedEvent event = eventCaptor.getValue();
        assertEquals(1L, event.orderId());
        assertEquals(1L, event.productId());
        assertEquals(3, event.quantity());

    }

    @Test
    @DisplayName("Выбросить InsufficientStockException, когда товара недостаточно.")
    void shouldTrowInsufficientStockExceptionWhenNotEnoughStock() {

        Long productId = 1L;
        int quantity = 100;
        ReserveRequest request = new ReserveRequest(productId, quantity);

        Product product = Product.createProduct("iPhone 17Pro", 10, new BigDecimal("75000.00"));
        ReflectionTestUtils.setField(product, "id", productId);

        //Атомарный UPDATE вернул 0, то есть не удалось зарезервировать
        when(productRepository.reserveProduct(productId, quantity)).thenReturn(0);
        when(productRepository.findById(productId)).thenReturn(Optional.of(product));

        //Проверяем вызов на exception
        InsufficientStockException exception = assertThrows(
                InsufficientStockException.class,
                () -> orderReservationService.reserveProduct(request)
        );

        assertTrue(exception.getMessage().contains("Недостаточно товара")
                , "Сообщение должно содержать: 'Недостаточно товара'");

        assertEquals(product.getAvailableQuantity()
                , exception.getAvailableQuantity()
                , "Доступное количество должно быть " + product.getAvailableQuantity());

        //Проверяем, что заказ не был создан
        verify(orderRepository, never()).save(any(Order.class));
        verify(eventPublisher, never()).publishEvent(any());

    }

    @Test
    @DisplayName("Выбрасываем исключение NotFoundException, когда товар не найден.")
    void shouldThrowNotFoundExceptionWhenProductNotFound() {
        Long productId = 999L;
        int quantity = 3;
        ReserveRequest request = new ReserveRequest(productId, quantity);

        //Делаем UPDATE, возвращает 0, товар не найден
        when(productRepository.reserveProduct(productId, quantity)).thenReturn(0);
        when(productRepository.findById(productId)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class,
                () -> orderReservationService.reserveProduct(request));

        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    @DisplayName("Проверка вызова reserveProduct с правильными параметрами.")
    void shouldCallReserveProductWithCorrectParameters() {
        Long productId = 5L;
        int quantity = 3;
        ReserveRequest request = new ReserveRequest(productId, quantity);

        when(productRepository.reserveProduct(productId, quantity)).thenReturn(1);
        when(productRepository.findById(productId)).thenReturn(
                Optional.of(Product.createProduct("Huawei 11", 10, new BigDecimal("5000.00"))));
        when(orderRepository.save(any())).thenReturn(
                Order.createReservation(productId, quantity, new BigDecimal("5000.00")));
        when(orderMapper.toResponse(any())).thenReturn(
                new OrderResponse(
                        1L,
                        productId,
                        quantity,
                        new BigDecimal("5000.00"),
                        new BigDecimal("15000.00"),
                        OrderStatus.RESERVED,
                        LocalDateTime.now()

                )
        );

        orderReservationService.reserveProduct(request);

        //Проверяем, что reserveProduct был вызван с нужными параметрами
        verify(productRepository).reserveProduct(eq(productId), eq(quantity));

    }

}
