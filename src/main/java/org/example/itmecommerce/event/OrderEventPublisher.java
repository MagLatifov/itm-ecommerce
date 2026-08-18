package org.example.itmecommerce.event;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;


/**
 * Слушатель событий заказа и публикация в Kafka.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class OrderEventPublisher {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    private static final String ORDER_EVENTS_TOPIC = "order-events";


    /**
     * Обработка события OrderReservedEvent.
     * После успешного commit транзакции при резервировании товара
     */
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleOrderReserved(OrderReservedEvent event) {
        log.info("Публикация события OrderReservedEvent в Kafka: orderId={}", event.orderId());
        sendToKafka("order-reserved", event);
    }

    /**
     * Обработка события OrderPaidEvent.
     * После успешной оплаты
     */
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleOrderPaid(OrderPaidEvent event) {
        log.info("Публикация события OrderPaidEvent в Kafka: orderId={}", event.orderId());
        sendToKafka("order-paid", event);
    }

    /**
     * Обработка события OrderCancelledEvent.
     * После отмены заказа
     */
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleOrderCancelled(OrderCancelledEvent event) {
        log.info("Публикация события OrderCancelledEvent в Kafka: orderId={}", event.orderId());
        sendToKafka("order-cancelled", event);
    }

    /**
     * Обработка событие OrderExpiredEvent
     * Отправляем в Kafka после успешного commit транзакции
     */
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleOrderExpired(OrderExpiredEvent event) {
        log.info("Публикуем события OrderExpiredEvent в Kafka: orderId={}", event.orderId());
        sendToKafka("order-expired", event);
    }

    /**
     * Отправить событие в Kafka.
     */
    private void sendToKafka(String key, Object event) {
        CompletableFuture<SendResult<String, Object>> future =
                kafkaTemplate.send(ORDER_EVENTS_TOPIC, key, event);

        future.orTimeout(5, TimeUnit.MILLISECONDS)
              .whenComplete((result, ex) -> {
                    if (ex == null) {
                        // Успешная отправка
                        log.debug("Событие {} успешно отправлено в Kafka: topic={}, partition={}, offset={}",
                                key,
                                result.getRecordMetadata().topic(),
                                result.getRecordMetadata().partition(),
                                result.getRecordMetadata().offset()
                        );
                    } else {
                        //Ошибка отправки
                        log.error("Ошибка при отправке события {} в Kafka: {}",
                                key, ex.getMessage(), ex);
                    }
                });
    }

}
