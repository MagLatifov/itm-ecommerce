package org.example.itmecommerce.repository;

import org.example.itmecommerce.BaseIntegrationTest;
import org.example.itmecommerce.domain.entity.Product;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Интеграционные тесты для ProductRepository.
 * Проверяем реальное взаимодействие с БД.
 * Проверяем атомарные UPDATE
 */
@DisplayName("Интеграционные тесты для Product Repository")
@Transactional
class ProductRepositoryIntegrationTest extends BaseIntegrationTest {

    @Autowired //Внедряем реальный Spring-бин
    private ProductRepository productRepository;

    @Test
    @DisplayName("Успешно создаем товар и находим товар.")
    void shouldCreateAndFindProduct() {

        Integer quantity = 100;
        BigDecimal price = new BigDecimal("25000.00");

        //Создаем продукт
        Product product = Product.createProduct("Oppo Photo DeLux", quantity, price);

        // Сохраняем
        Product saved = productRepository.save(product);

        //Проверяем, что получилось
        assertNotNull(saved.getId(), "ID должен быть установлен после сохранения.");

        //Если успешно создался товар, находим по ID
        Optional<Product> foundProduct = productRepository.findById(saved.getId());
        assertTrue(foundProduct.isPresent(), "Товар должен быть найден.");
        assertEquals("Oppo Photo DeLux", foundProduct.get().getName(), "Наименование должно совпадать.");
        assertEquals(100, foundProduct.get().getAvailableQuantity(), "Количество должно совпадать.");

    }

    @Test
    @DisplayName("Атомарный reserveProduct должен успешно зарезервировать товар.")
    void shouldReserveProductAtomically() {

        String name = "Samsung Photo DeLux";
        Integer quantity = 100;
        BigDecimal price = new BigDecimal("2500.00");

        Product product = Product.createProduct(name, quantity, price);
        Product saved = productRepository.save(product);

        //Вызываем метод резервирования
        int updateRows = productRepository.reserveProduct(saved.getId(), 20);

        //Проверяем отработку метода
        assertEquals(1, updateRows, "Должна быть обновлена 1 строка.");

        //Проверяем, что изменения произошли и остатки изменились
        Product updatedProduct = productRepository.findById(saved.getId()).orElseThrow();
        assertEquals(80, updatedProduct.getAvailableQuantity(), "Доступно товара должно остаться 80.");
        assertEquals(20, updatedProduct.getReservedQuantity(), "Зарезервировано должно быть 20.");

    }

    @Test
    @DisplayName("Атомарный reserveProduct, возвращает 0, если количество товара недостаточно.")
    void shouldReturnZeroWhenNotEnoughStock() {

        String name = "Honor 19Pro";
        Integer quantity = 5;
        BigDecimal price = new BigDecimal("2500.00");

        Product product = Product.createProduct(name, quantity, price);
        Product saved = productRepository.save(product);

        //Делаем резервирование
        int updateRows = productRepository.reserveProduct(saved.getId(), 10);

        //Проверка метода reserveProduct
        assertEquals(0, updateRows, "Должно вернуть 0 строк обновления.");

        //Проверяем, что ничего не изменилось, из-за того,
        // что кол-во товара меньше, чем хотим зарезервировать
        Product updatedProduct = productRepository.findById(saved.getId()).orElseThrow();
        assertEquals(5, updatedProduct.getAvailableQuantity(), "Доступно должно остаться 5.");
        assertEquals(0, updatedProduct.getReservedQuantity(), "Зарезервировано должно остаться 0.");

    }

    @Test
    @DisplayName("Атомарный метод confirmPayment, после оплаты правильно списываем зарезервированный товар.")
    void shouldConfirmPayment() {

        //Создаем товар
        String name = "Huawei 1ProMax";
        Integer quantity = 5;
        BigDecimal price = new BigDecimal("1500.00");

        Product product = Product.createProduct(name, quantity, price);
        Product saved = productRepository.save(product);

        //Сначала резервируем, перед оплатой
        productRepository.reserveProduct(saved.getId(), 3);

        //После этого оплачиваем
        int updateRows = productRepository.confirmPayment(saved.getId(), 3);

        //Проверяем, что вернул метод (1)
        assertEquals(1, updateRows, "Должно быть 1 обновление, если прошла удачна оплата.");

        //Теперь проверяем остатки
        Product updatedProduct = productRepository.findById(saved.getId()).orElseThrow();
        assertEquals(2, updatedProduct.getAvailableQuantity(),"Доступное количество, должно остаться 2.");
        assertEquals(0, updatedProduct.getReservedQuantity(), "Зарезервировано должно стать 0.");
    }

    @Test
    @DisplayName("Атомарный метод releaseReservation, возвращает товар на склад")
    void shouldReleaseReservation() {
        //Создаем товар
        String name = "Huawei 1ProMax";
        Integer quantity = 5;
        BigDecimal price = new BigDecimal("1500.00");

        Product product = Product.createProduct(name, quantity, price);
        Product saved = productRepository.save(product);

        //Резервируем товар
        productRepository.reserveProduct(saved.getId(), 3);

        //Теперь возвращаем товар
        int updateRows = productRepository.releaseReservationProduct(saved.getId(), 3);

        assertEquals(1, updateRows, "Должен вернуть 1 обновление.");

        //Далее поверяем остатки, вернулся ли товар
        Product updatedProduct = productRepository.findById(saved.getId()).orElseThrow();
        assertEquals(5, updatedProduct.getAvailableQuantity(),"Доступно должно быть 5 штук.");
        assertEquals(0, updatedProduct.getReservedQuantity(), "Зарезервировано должно быть 0.");

    }

    @Test
    @DisplayName("Метод findOutOfStockProducts, находим заказы с нулевым остатком (закончились).")
    void shouldFindOutOfStockProducts() {

        //Создаем несколько товаров с нулевым остатком
        productRepository.save(
                Product.createProduct("Nokia 3230", 10, new BigDecimal("45000.00")));
        productRepository.save(
                Product.createProduct("Asus Padfone 2", 0, new BigDecimal("5500.00")));
        productRepository.save(
                Product.createProduct("Huawei P30 Pro", 0, new BigDecimal("8500.00")));

        // Вызываем метод
        var outOfStockProducts = productRepository.findOutOfStockProducts();

        //Проверяем
        assertEquals(2, outOfStockProducts.size(), "Количество с нулевым остатком должно быть 2.");

    }

    @Test
    @DisplayName("Метод getTotalAvailableQuantity, возвращает общее количество доступных товаров.")
    void shouldCalculateTotalAvailableQuantity() {

        //Создаем товары
        productRepository.save(
                Product.createProduct("Nokia 3230", 10, new BigDecimal("45000.00")));
        productRepository.save(
                Product.createProduct("Asus Padfone 2", 35, new BigDecimal("5500.00")));
        productRepository.save(
                Product.createProduct("Huawei P30 Pro", 15, new BigDecimal("8500.00")));

        //Вызываем сам метод
        Long totalAvailableQuantity = productRepository.getTotalAvailableQuantity();

        //Проверяем
        assertEquals(60, totalAvailableQuantity, "Общее количество доступного товара должно быть 60.");

    }

}
