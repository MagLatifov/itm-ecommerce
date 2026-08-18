package org.example.itmecommerce.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * Конфигурация для сервиса истечения резервов.
 * Значения берутся из application.yml
 */
@ConfigurationProperties(prefix = "order.expiration")
@Getter
@Setter
public class OrderExpirationProperties {

    /**
     * Cron-выражение для запуска задачи.
     */
    private String cron = "0 * * * * *";

    /**
     * Время резервирования в минутах.
     * Через это время резерв истекает.
     */
    private int reservationTimeoutMinutes = 15;

    /**
     * Размер батча для обработки (пагинация).
     * Сколько заказов обрабатывать за один раз.
     */
    private int batchSize = 100;

    /**
     * Максимальное количество батчей за один проход(запрос).
     * Нужна для защиты от бесконечного цикла, если заказов очень много.
     */
    private int maxBatchesPerRun = 10;

    /**
     * Задержка между батчами в миллисекундах.
     * Снижает нагрузку на БД при обработке большого количества заказов.
     */
    private long delayBetweenBatchesMs = 100;

    /**
     * Вычислить пороговое время (текущее время - timeout).
     * Пороговое время нужно для поиска просроченных заказов
     */
    public LocalDateTime calculateThreshold() {
        return LocalDateTime.now().minusMinutes(reservationTimeoutMinutes);
    }

    /**
     * Вычислить максимальное количество заказов для обработки за один запуск.
     */
/*    public int getMaxOrdersPerRun() {
        return batchSize * maxBatchesPerRun;
    }*/

}
