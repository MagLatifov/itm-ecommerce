package org.example.itmecommerce.service.order;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.itmecommerce.domain.OrderStatus;
import org.example.itmecommerce.domain.entity.Order;
import org.example.itmecommerce.dto.OrderResponse;
import org.example.itmecommerce.exception.NotFoundException;
import org.example.itmecommerce.mapper.OrderMapper;
import org.example.itmecommerce.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Сервис для чтения заказов (CQRS - Query Side).
 * - Получение информации о заказах
 * - Фильтрация по статусу
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class OrderQueryService {

    private final OrderRepository orderRepository;
    private final OrderMapper orderMapper;

    /**
     * Получить информацию о заказе по ID.
     */
    @Transactional(readOnly = true)
    public OrderResponse getOrder(Long orderId) {

        log.info("Получаем информаию о заказе #{}", orderId);

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new NotFoundException("Не найден заказ #" + orderId));

        return orderMapper.toResponse(order);

    }

    /**
     * Получить все заказы в определенном статусе.
     */
    @Transactional(readOnly = true)
    public List<OrderResponse> getOrdersByStatus(OrderStatus status) {
        log.info("Получаем заказы со статусом <{}>", status);
        List<Order> orders = orderRepository.findByStatus(status);
        return orderMapper.toResponseList(orders);
    }

    /**
     * Получить все заказы пользователя по productId.
     */
    @Transactional(readOnly = true)
    public List<OrderResponse> getOrdersByProductId(Long productId) {
        log.info("Получаем заказы пользователя по productId #{}", productId);
        List<Order> orders = orderRepository.findByProductId(productId);
        return orderMapper.toResponseList(orders);
    }

}
