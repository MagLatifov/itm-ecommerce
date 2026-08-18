package org.example.itmecommerce.config;

import net.javacrumbs.shedlock.core.LockProvider;
import net.javacrumbs.shedlock.provider.jdbctemplate.JdbcTemplateLockProvider;
import net.javacrumbs.shedlock.spring.annotation.EnableSchedulerLock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;

import javax.sql.DataSource;

/**
 * Конфигурация для планировщика
 */
@Configuration
@EnableScheduling
@EnableSchedulerLock(defaultLockAtMostFor = "10m")
public class SchedulerConfig {

    /**
     * Создаем LockProvider на основе JDBC, для работы с таблицей shedlock
     */
    @Bean
    public LockProvider lockProvider(DataSource dataSource) {
        return new JdbcTemplateLockProvider(
                JdbcTemplateLockProvider.Configuration.builder()
                        .withJdbcTemplate(new JdbcTemplate(dataSource))
                        .usingDbTime()
                        .build()
        );
    }

    /**
     * Настраиваем пул потоков для @Scheduled задач.
     * По умолчанию использует один поток для всех @Scheduled задач.
     * Если одна задача зависнет другие задачи не будут выполняться до ее завершения.
     * Создаем пул из 5 потоков, чтобы работать параллельно.
     * Его автоматически подхватывает Scheduling
     */
    /*@Bean
    public ThreadPoolTaskScheduler taskScheduler() {
        ThreadPoolTaskScheduler scheduler = new ThreadPoolTaskScheduler();
        scheduler.setPoolSize(5); // количество потоков для фоновых задач
        scheduler.setThreadNamePrefix("scheduled-task-");
        scheduler.setWaitForTasksToCompleteOnShutdown(true); // Ждем завершения, при остановке
        scheduler.setAwaitTerminationSeconds(30); // Ждем максимум 30 секунд, после чего принудительно закрываем
        return scheduler;
    }*/

}
