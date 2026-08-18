package org.example.itmecommerce.service.order;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderReservationService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final OrderMapper orderMapper;
    private final ApplicationEventPublisher eventPublisher;

    //Создаем новый заказ и резервируем товар
    // Алгоритм следующий
    // -- Атомарно уменьшаем availableQuantity и увеличиваем reservedQuantity
    // -- Если не получилось, то есть если вернуло 0 - проверяем причину и бросаем исключение.
    // -- Получаем товар с актуальной ценой.
    // -- Создаем заказ с фиксированной ценой.
    // -- Сохраняем заказ в БД.
    // -- Публикуем событие в Kafka (используя ApplicationEventPublisher)
    // -- Return DTO клиенту

    // Атомарность обеспечивается через СУБД (PostgresSQL)
    // Race condition обрабатывается через условие availableQuantity >= quantity
    @Transactional
    public OrderResponse reserveProduct(ReserveRequest request) {

        log.info("Резервирование товара {} (количество: {})",
                request.productId(), request.quantity());

        // Атомарно резервируем товар. БД проверяет availableQuantity >= quantity
        int updatedRows = productRepository.reserveProduct(
                request.productId(),
                request.quantity()
        );

        //Проверяем результат
        if (updatedRows == 0) {
            handleReservationFailure(request.productId(), request.quantity());
        }

        //Загружаем товар для получения цены
        // Товар зарезервирован, теперь читаем данные
        Product product = productRepository.findById(request.productId())
                .orElseThrow(() -> new NotFoundException("Товар не найден."));

        //Теперь создаем заказ
        // Устанавливаем статус RESERVED
        // Вычисляем total_price = unitPrice * quantity
        // Устанавливаем createdAt = now
        Order order = Order.createReservation(
                product.getId(),
                request.quantity(),
                product.getPrice()
        );

        //Сохраняем заказ
        orderRepository.save(order);
        log.info("Заказ {} создан для товара {} (сумма: {})",
                order.getId(), request.productId(), order.getTotalPrice());

        // Публикуем событие в kafka
        eventPublisher.publishEvent(new OrderReservedEvent(
                order.getId(),
                order.getProductId(),
                order.getQuantity(),
                order.getTotalPrice(),
                order.getCreatedAt()
        ));

        log.debug("Событие OrderReservedEvent опубликовано для заказа с ID: {}", order.getId());

        return orderMapper.toResponse(order);

    }

    /**
     * Обрабатываем, неудачное резервирования.
     * Находим причину и бросаем соответствующее исключение.
     */
    private void handleReservationFailure(Long productId, Integer requestedQuantity) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> {
                    log.warn("Товар ID:{}, не найден при резервировании", productId);
                    return new NotFoundException("Товар не найден");
                });

        if (!product.hasEnoughStock(requestedQuantity)) {
            log.warn("Недостаточно товара ID: {}. Доступно {}, запрошено {}",
                    productId, product.getAvailableQuantity(), requestedQuantity);
            throw new InsufficientStockException(
                    "Недостаточно товара на складе. Доступно: " + product.getAvailableQuantity(),
                    product.getAvailableQuantity()
            );
        }

        // Товар есть, но UPDATE вернул 0
        throw new IllegalStateException(
                "Неожиданная ошибка при резервировании товара с ID: " + productId);
    }

}
