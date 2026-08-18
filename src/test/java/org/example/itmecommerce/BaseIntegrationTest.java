package org.example.itmecommerce;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

/**
 * Базовый абстрактный класс для интеграционных тестов.
 * - Поднимаем реальный PostgreSQL
 * - Тесты изолируются, то есть каждый выполняется в своей транзакции
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@ActiveProfiles("test")
public abstract class BaseIntegrationTest {

    private static final PostgreSQLContainer<?> POSTGRES_CONTAINER;

    //Делаем статический блок, для того чтобы загрузить один раз
    static {
        POSTGRES_CONTAINER = new PostgreSQLContainer<>(
                DockerImageName.parse("postgres:16-alpine"))
                .withDatabaseName("testdb")
                .withUsername("test")
                .withPassword("test");

        //Запускаем контейнер
        POSTGRES_CONTAINER.start();

        // Нужен для корректной остановки
        Runtime.getRuntime().addShutdownHook(new Thread(
                () -> {
                    if (POSTGRES_CONTAINER.isRunning()) {
                        POSTGRES_CONTAINER.stop();
                    }
                }));
    }

    /**
     * Передаем свойства подключения к БД в Spring.
     */
    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES_CONTAINER::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES_CONTAINER::getUsername);
        registry.add("spring.datasource.password", POSTGRES_CONTAINER::getPassword);
        registry.add("spring.datasource.driver-class-name", POSTGRES_CONTAINER::getDriverClassName);

        // Отключаем Liquibase для тестов
        registry.add("spring.liquibase.enabled", () -> false);

        // Отключаем ShedLock для тестов
        registry.add("shedlock.enabled", () -> false);

        // Отключаем Kafka для тестов
        registry.add("spring.kafka.bootstrap-servers", () -> "localhost:9092");
    }
}
