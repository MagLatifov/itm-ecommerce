package org.example.itmecommerce.repository;

import jakarta.persistence.LockModeType;
import org.example.itmecommerce.domain.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    //Будем делать атомарные операции

    //Атомарное резервирование товара
    //Это например выгодно, так как мы не будем делать два запроса (SELECT + UPDATE)
    //А вместо этого делаем один запрос UPDATE, который сам проверит доступность товара
    // и обновит остатки
    //Как это работает
    // -- БД проверяет условие: availableQuantity >= quantity
    // -- Если условие выполняется, обновляем поля и возвращаем 1 (Успех)
    // -- Если условие не выполняется, не обновляем ничего и возвращаем 0 (Неудача)
    // Здесь в данном случаем обновление поля version происходит автоматически с помощью
    // аннотации @Version, также проверяется version
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE Product p SET p.availableQuantity = p.availableQuantity - :quantity, " +
            "p.reservedQuantity = p.reservedQuantity + :quantity " +
            "WHERE p.id = :id AND p.availableQuantity >= :quantity")
    int reserveProduct(@Param("id") Long id, @Param("quantity") int quantity);


    //Атомарно подтверждаем, также факт оплаты и списание зарезервированного товара
    //Пользователь оплатил заказ, списываем зарезервированный товар
    //Товар просто убирается из резерва
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE Product p SET p.reservedQuantity = p.reservedQuantity - :quantity " +
            "WHERE p.id = :id AND p.reservedQuantity >= :quantity")
    int confirmPayment(@Param("id") Long id,
                       @Param("quantity") int quantity);

    //Атомарно также делаем возврат резерва (отмена заказа или истечение срока резерва)
    //Происходит, когда отмененный или истек срок резерва (15 минут, как по условию, без оплаты)
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE Product p SET p.availableQuantity = p.availableQuantity + :quantity, " +
            "p.reservedQuantity = p.reservedQuantity - :quantity " +
            "WHERE p.id = :id AND p.reservedQuantity >= :quantity")
    int releaseReservationProduct(@Param("id") Long id,
                                  @Param("quantity") int quantity);

    //Найти товар по ID с пессимистической блокировкой.
    //Это нужно, когда например останется одна единица товара, то
    // когда два пользователя одновременно пытаются купить последнюю единицу товара,
    // нужно гарантировать, что только один из них успеет его купить
    // Вообще используется, если есть сложная бизнес логика (например рассчитываем там скидку и т.д.)
    // Если нужно прочитать данные и гарантировать, что они не изменяться
    // Когда нужно сделать несколько операций с одним товаром в рамках одной транзакции
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Product p WHERE p.id = :id")
    Optional<Product> findByIdWithLock(@Param("id") Long id);

    //Методы для аналитики или для админки

    //Метод, который возвращает все товары с нулевым остатком.
    // Нужен бывает, когда есть необходимость показать товары которые закончились
    @Query("SELECT p FROM Product p WHERE p.availableQuantity = 0")
    List<Product> findAllAvailable();

    // Подсчитаем общее количество товаров на складе
    // Нужен бывает для мониторинга и статистики
    @Query("SELECT SUM(p.availableQuantity) FROM Product p")
    Long getTotalAvailableQuantity();

    // Подсчитаем общее количество зарезервированных товаров
    @Query("SELECT SUM(p.reservedQuantity) FROM Product p")
    Long getTotalReservedQuantity();

    /**
     * Находим все товары с нулевым остатком
     * Данный метод нужен, что показывать какие товары закончились
     */
    @Query("SELECT p FROM Product p WHERE p.availableQuantity = 0")
    List<Product> findOutOfStockProducts();

}
