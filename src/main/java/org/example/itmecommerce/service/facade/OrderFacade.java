package org.example.itmecommerce.service.facade;

import lombok.RequiredArgsConstructor;
import org.example.itmecommerce.domain.OrderStatus;
import org.example.itmecommerce.dto.OrderResponse;
import org.example.itmecommerce.dto.ReserveRequest;
import org.example.itmecommerce.service.order.OrderCancellationService;
import org.example.itmecommerce.service.order.OrderPaymentService;
import org.example.itmecommerce.service.order.OrderQueryService;
import org.example.itmecommerce.service.order.OrderReservationService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Фасад для работы с заказами.
 * --
 * - Единая точка входа для контроллера
 */
@Service
@RequiredArgsConstructor
public class OrderFacade {

    private final OrderReservationService reservationService;
    private final OrderPaymentService paymentService;
    private final OrderCancellationService cancellationService;
    private final OrderQueryService queryService;

    //Резервирование товара
    public OrderResponse reserveProduct(ReserveRequest request) {
        return reservationService.reserveProduct(request);
    }

    //Оплата заказа
    public OrderResponse payOrder(Long orderId) {
        return paymentService.payOrder(orderId);
    }

    //Отмена заказа
    public void cancelOrder(Long orderId) {
        cancellationService.cancelOrder(orderId);
    }

    //Получение информации о заказа
    public OrderResponse getOrder(Long orderId) {
        return queryService.getOrder(orderId);
    }

    //Получение закзов с определенным статусом
    public List<OrderResponse> getOrdersByStatus(OrderStatus status) {
        return queryService.getOrdersByStatus(status);
    }

}
