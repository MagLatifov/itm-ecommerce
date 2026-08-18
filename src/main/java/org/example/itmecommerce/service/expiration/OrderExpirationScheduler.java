package org.example.itmecommerce.service.expiration;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.example.itmecommerce.config.OrderExpirationProperties;
import org.example.itmecommerce.domain.OrderStatus;
import org.example.itmecommerce.domain.entity.Order;
import org.example.itmecommerce.repository.OrderRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Для фоновой задачи отмены просроченных резервов.
 * - Запускает задачи по расписанию
 * - Производит поиск просроченных заказов с пагинацией
 * - Производит координация между поиском и отменой заказов
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class OrderExpirationScheduler {

    private final OrderRepository orderRepository;
    private final OrderExpirationCommandService commandService;
    private final OrderExpirationProperties properties;

    /**
     * Задача отмены просроченных резервов.
     * cron = "${order.expiration.cron}" — читается из application.yml
     * По умолчанию: "0 * * * * *" (каждую минуту)
     */
    @Scheduled(cron = "${order.expiration.cron}")
    @SchedulerLock(
            name = "expireReservationsTask",
            lockAtLeastFor = "${shedlock.task.expire-reservations.lock-at-least-for}",
            lockAtMostFor = "${shedlock.task.expire-reservations.lock-at-most-for}"
    )
    public void expiredOldReservations() {

        LocalDateTime startTime = LocalDateTime.now();
        int totalProcessed = 0;
        int totalErrors = 0;
        int batchNumber = 0;

        log.debug("Начинаем задачу по отмены просроченных резервов.");

        //Обрабатываем заказы батчами до лимита
        // Это делается для того, чтобы не загружать все сразу, а порциями обрабатывать
        while(batchNumber < properties.getMaxBatchesPerRun()) {

            List<Order> batch = findExpiredOrdersBatch(batchNumber);

            //Если батч пустой, значит заказов больше нет, выходим
            if (batch.isEmpty()) { break; }

            log.debug("Обрабатываем батч #{} ({} заказов)", batchNumber + 1, batch.size());

            //Обрабатываем каждый заказ в батче
            for (Order order : batch) {
                try {
                    boolean cancelled = commandService.cancelExpiredOrder(order.getId());
                    if (cancelled) {
                        totalProcessed++;
                    }
                } catch (Exception ex) {
                    totalErrors++;
                    log.error("Ошибка при отмене заказа #{}: {}",
                            order.getId(), ex.getMessage(), ex);
                }
            }

            batchNumber++;

            //Делаем задержку между обработкой батчей,
            // для снижения нагрузки на БД
            if (batchNumber < properties.getMaxBatchesPerRun()) {
                try {
                    Thread.sleep(properties.getDelayBetweenBatchesMs());
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    log.warn("Поток прерван во время задержки между батчами");
                    break;
                }
            }
        }

        // Logging результат
        long durationMs = Duration.between(startTime, LocalDateTime.now()).toMillis();

        if (totalProcessed > 0 || totalErrors > 0) {
            log.info("Отмена резервов завершена: обработано={}, ошибок={}, время={} мс, батчей={}",
                    totalProcessed, totalErrors, durationMs, batchNumber);
        } else {
            log.debug("Просроченных резервов не найдено");
        }

    }

    /**
     * Найти батч просроченных заказов (пагинация).
     */
    private List<Order> findExpiredOrdersBatch(int batchNumber) {

        LocalDateTime threshold = properties.calculateThreshold();

        var pageable = PageRequest.of(batchNumber, properties.getBatchSize());

        return orderRepository.findExpiredReservationsWithPagination(
                OrderStatus.RESERVED,
                threshold,
                pageable
        );

    }

}
