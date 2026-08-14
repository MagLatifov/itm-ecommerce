package org.example.itmecommerce.repository;

import org.example.itmecommerce.domain.OrderStatus;
import org.example.itmecommerce.domain.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

//Репозиотрий для работы с таьлицей заказов
@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    //Найти все просроченные резервы
    //Он нужен для фоновой задачи, которая будет через какое то время искать
    //заказы ос статусом RESERVED, созданные более 15 минут назад
    //Ищем сначала со статусом RESERVED
    //И затем, где createdAt < (текущее время - 15 минут)
    //Возвращаем этот список
    @Query("SELECT o FROM Order o WHERE o.status = :status AND o.createdAt < :threshold")
    List<Order> findExpiredReservations(
            @Param("status") OrderStatus status,
            @Param("threshold") LocalDateTime threshold
       );

    //Найти просроченные заказы с пагинацией
    @Query("SELECT o FROM Order o WHERE o.status = :status AND o.createdAt < :threshold " +
            "ORDER BY o.createdAt ASC")
    List<Order> findExpiredReservationsWithPagination(
            @Param("status") OrderStatus status,
            @Param("threshold") LocalDateTime threshold,
            Pageable pageable
    );

    //Подсчитываем количество просроченных заказов
    // Данный метод нужен для Scheduler, чтоб знал есть еще заказы для обработки
    @Query("SELECT COUNT(o) FROM Order o WHERE o.status = :status AND o.createdAt < :threshold")
    long countExpiredReservations(
            @Param("status") OrderStatus status,
            @Param("threshold") LocalDateTime threshold
    );


    //Поиск заказа по ID и статусу
    //Нужно когда назодим заказ и убеждаемся , что он в нужном статусе
    //Например, при оплате хотим найти заказ и убедиться , что он находится в статусе RESERVED
    Optional<Order> findByIdAndStatus(Long id, OrderStatus status);

    //Найти все заказы по productId
    //Нужно бывает для админки , аналитики , чтобы посмотреть
    //все заказы конкретного товара
    List<Order> findByProductId(Long productId);

    // Найти все заказы в определенном статусе
    // Нужен для мониторинга и админки
    List<Order> findByStatus(OrderStatus status);

    //Подсчитать количество заказов в определенном статусе
    //Нужен для статистики, мониторинга ....
    long countByStatus(OrderStatus status);

    //Подсчитать обзую сумму заказаов в определеном статусе
    @Query("SELECT SUM(o.totalPrice) FROM Order o WHERE o.status = :status")
    BigDecimal getSumTotalPriceByStatus(@Param("status") OrderStatus status);

    // Заказы созданные после указанной даты
    // Нужен для аналитики, допустим показать закзаы созданные за цеоый дент или за послений час...
    // За последний час, расчитываем так: LocalDateTime.now().minusHours(1)
    List<Order> findByCreatedAtAfter(LocalDateTime createdAt);

    //Метод возвразает заказы созданные между двумя датами
    // Показывает заказы за опрнднлнный период, нужет для мониторинга
    // Допустим вычисляем вот так start = LocalDate.now().minusDays(1).atStartOfDay()
    // И end = LocalDate.now().atStartOfDay()
    List<Order> findByCreatedAtBetween(LocalDateTime start, LocalDateTime end);

}
