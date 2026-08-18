package org.example.itmecommerce.service.order;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.itmecommerce.domain.OrderStatus;
import org.example.itmecommerce.domain.entity.Order;
import org.example.itmecommerce.dto.OrderResponse;
import org.example.itmecommerce.event.OrderCancelledEvent;
import org.example.itmecommerce.event.OrderPaidEvent;
import org.example.itmecommerce.exception.NotFoundException;
import org.example.itmecommerce.exception.OrderStatusException;
import org.example.itmecommerce.exception.PaymentException;
import org.example.itmecommerce.mapper.OrderMapper;
import org.example.itmecommerce.repository.OrderRepository;
import org.example.itmecommerce.repository.ProductRepository;
import org.example.itmecommerce.service.payment.PaymentGateway;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderPaymentService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final PaymentGateway paymentGateway;
    private final OrderMapper orderMapper;
    private final ApplicationEventPublisher eventPublisher;

    /** Оплата заказа
     * Находим заказ и проверяем, что в статусе RESERVED
     * Вызываем внешний платежный шлюз
     * Если платеж прошел (успех)
     * атомарно списываем зарезервированный товар
     * меняем статус заказа PAID
     * Публикуем событие OrderPaidEvent
     * Если не получилось провести оплату
     * атомарно возвращаем товар на склад
     * меняем статус на CANCELED
     * публикуем событие OrderCancelledEvent
     * Если не прошел платеж , то откатываем все и резерв тоже
     */
    @Transactional
    public OrderResponse payOrder(Long orderId) {

        log.info("Начало оплаты заказа ID: {}", orderId);

        //Находим заказа и проверяем его статус
        Order order = findOrderForPayment(orderId);

        //Вызываем платежный шлюз
        boolean paymentSuccess = processPayment(order);

        if (paymentSuccess) {
            return handleSuccessfulPayment(order);
        } else {
            return handleFailedPayment(order);
        }
    }

    /**
     * Находим заказ для оплаты и проверяем статус.
     */
    private Order findOrderForPayment(Long orderId) {

        return orderRepository.findByIdAndStatus(orderId, OrderStatus.RESERVED)
                .orElseThrow(() -> {

                    //Проверяем есть ли такой заказ вообще
                    Order existingOrder = orderRepository.findById(orderId)
                            .orElseThrow(() -> new NotFoundException("Заказ не найден."));

                    //Заказ есть, но статус неправильный
                    log.warn("Заказ #{} в статусе {}, ожидался RESERVED",
                            orderId, existingOrder.getStatus());

                    return new OrderStatusException(
                            "Нельзя оплатить заказ в статусе " + existingOrder.getStatus(),
                            existingOrder.getStatus(),
                            OrderStatus.RESERVED
                    );
                });
    }

    /**
     * Вызвать платежный шлюз.
     */
    private boolean processPayment(Order order) {

        try {
            log.debug("Вызываем платежный шлюз для заказа #{} на сумму {}",
                    order.getId(), order.getTotalPrice());
            return paymentGateway.process(order.getId(), order.getTotalPrice());
        } catch (Exception ex) {
            log.error("Ошибка платежного шлюза для заказа #{}", order.getId(), ex);
            throw new PaymentException(
                    "Ошибка обработки платежа: " + ex.getMessage(),
                    ex
            );
        }
    }

    /**
     * Обработка успешной оплаты.
     */
    private OrderResponse handleSuccessfulPayment(Order order) {
        log.info("Оплата заказа #{} успешна", order.getId());
        //Атомарно списываем зарезервированный товар
        int updatedRows = productRepository.confirmPayment(
                order.getProductId(),
                order.getQuantity()
        );

        if (updatedRows == 0) {
            log.error("Ошибка при списании товара для заказа #{}", order.getId());
            throw new IllegalStateException("Ошибка при списании зарезервированного товара");
        }

        // Меняем статус
        order.changeStatus(OrderStatus.PAID);
        orderRepository.save(order);

        // Публикуем событие
        eventPublisher.publishEvent(new OrderPaidEvent(
                order.getId(),
                order.getTotalPrice()
        ));
        return orderMapper.toResponse(order);

    }

    /**
     * Обработка неудачной оплаты.
     */
    private OrderResponse handleFailedPayment(Order order) {

        log.warn("Оплата заказа #{} не удалась, отменяем резерв", order.getId());

        //Атомарно возвращаем товар на склад
        int updatedRows = productRepository.releaseReservationProduct(
                order.getProductId(),
                order.getQuantity()
        );

        if (updatedRows == 0) {
            log.error("Ошибка при возврате товара для заказа #{}", order.getId());
            throw new IllegalStateException("Ошибка при возврате зарезервированного товара");
        }

        // Меняем статус
        order.changeStatus(OrderStatus.CANCELLED);
        orderRepository.save(order);

        // Публикуем событие
        eventPublisher.publishEvent(new OrderCancelledEvent(
                order.getId(),
                "Оплата не прошла"
        ));

        log.debug("Событие OrderCancelledEvent опубликовано для заказа #{}", order.getId());

        return orderMapper.toResponse(order);
    }

}
