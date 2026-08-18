package org.example.itmecommerce.service.order;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.itmecommerce.domain.OrderStatus;
import org.example.itmecommerce.domain.entity.Order;
import org.example.itmecommerce.event.OrderCancelledEvent;
import org.example.itmecommerce.exception.NotFoundException;
import org.example.itmecommerce.exception.OrderStatusException;
import org.example.itmecommerce.repository.OrderRepository;
import org.example.itmecommerce.repository.ProductRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


/**
 * Сервис для отмены заказов.
 *
 * - Отмена заказа пользователя
 * - Возврат товара на склад
 * - Изменение статуса заказа на CANCELLED
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class OrderCancellationService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final ApplicationEventPublisher eventPublisher;

    /**
     * Отменить заказ (возврат товара на склад).
     */
    @Transactional
    public void cancelOrder(Long orderId) {

        log.info("Отмена заказа #{}", orderId);

        //Находим заказ
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new NotFoundException("Заказ с номером #" + orderId + " не найден."));

        //Проверяем статус
        if (order.getStatus() != OrderStatus.RESERVED) {
            log.warn("Нельзя отменить заказ #{}, который в статусе {}", orderId, order.getStatus());
            throw new OrderStatusException(
                    "Нельзя отменить заказ #"+ orderId + ", в статусе " + order.getStatus(),
                    order.getStatus(),
                    OrderStatus.RESERVED
            );
        }

        //Атомарно возвращаем товар на склад
        int updatedRows = productRepository.releaseReservationProduct(
                order.getProductId(),
                order.getQuantity()
        );

        if (updatedRows == 0) {
            log.error("Произошла ошибка при возврате товара, для заказа #{}", orderId);
            throw new IllegalStateException("Ошибка при возврате товара, зарезервированного заказаом #" + orderId);
        }

        //Меняем статус, если все прошли
        order.changeStatus(OrderStatus.CANCELLED);
        orderRepository.save(order);

        //Публикуем данное событие
        eventPublisher.publishEvent(new OrderCancelledEvent(
                order.getId(),
                "Заказ отменен пользователем."
        ));

        log.info("Заказ успешно отменен #{} - OrderCancelledEvent", orderId);
    }

}
