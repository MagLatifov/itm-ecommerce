package org.example.itmecommerce.service.expiration;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.itmecommerce.domain.OrderStatus;
import org.example.itmecommerce.domain.entity.Order;
import org.example.itmecommerce.event.OrderExpiredEvent;
import org.example.itmecommerce.repository.OrderRepository;
import org.example.itmecommerce.repository.ProductRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * Сервис для отмены одного просроченного заказа.
 * - Отменяем заказ в отдельной транзакции
 * - Возвращаем товар на склад через атомарный UPDATE
 * - Изменяем статус заказа на EXPIRED
 * - Публикуем события OrderExpiredEvent
 */

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderExpirationCommandService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final ApplicationEventPublisher eventPublisher;

    /**
     * Отменить один просроченный заказ.
     * -- Загружаем заказ из БД.
     * -- Проверяем статус (обеспечивая тем самым идемпотентность)
     * -- Атомарно возвращаем товар на склад.
     * -- Меняем статус заказа на EXPIRED
     * -- Публикуем событие OrderExpiredEvent
     */
    @Transactional
    public boolean cancelExpiredOrder(Long orderId) {

        log.debug("Начинаем отмену просроченного заказа {}", orderId);

        // Загружаем заказ
        Order order = orderRepository.findById(orderId).orElse(null);

        if (order == null) {
            log.warn("Заказ {} не найден для отмены", orderId);
            return false;
        }

        // Проверяем статус
        if (order.getStatus() != OrderStatus.RESERVED) {
            log.debug("Заказ #{} уже не в статусе RESERVED (текущий статус: {}), пропускаем его",
                    orderId, order.getStatus());
            return false;
        }

        // Если все нормально, атомарно возвращаем товар на склад и запоминаем результат
        int updatedRows = productRepository.releaseReservationProduct(
                order.getProductId(),
                order.getQuantity()
        );

        //Обрабатываем неудачу
        if (updatedRows == 0) {
            log.warn("Не удалось вернуть товар для заказа #{}. " +
                    "Возможно, он уже был оплачен или отменен другим процессом. Пропускаем.", orderId);
            return false;
        }

        // Изменяем статус заказа
        order.changeStatus(OrderStatus.EXPIRED);
        orderRepository.save(order);

        // Публикуем событие
        eventPublisher.publishEvent(new OrderExpiredEvent(
                order.getId(),
                order.getProductId(),
                order.getQuantity(),
                LocalDateTime.now()
        ));

        log.info("Заказ #{} отменен, товар #{} возвращен на склад", orderId, order.getProductId());

        return true;
    }

}
