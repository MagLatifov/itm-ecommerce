package org.example.itmecommerce.domain;

import org.example.itmecommerce.domain.entity.Product;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тесты для Entity Product.
 * - Проверим фабричный метод Product.create()
 * - Проверим валидацию данных
 * - Проверим дополнительные методы прописанные в классе
 */
@DisplayName("Тест Entity класса Product")
class ProductTest {

    @Nested
    @DisplayName("Тест фабричного метода createProduct")
    class CreateProductTests {

        @Test
        @DisplayName("Успешно создается товар с валидными данными")
        void shouldCreateProductSuccessfully() {
            //Готовим данные
            String name = "Samsung Galaxy S20";
            Integer quantity = 100;
            BigDecimal price = new BigDecimal("75000.00");

            //Делаем действие, то есть создаем товар
            Product product = Product.createProduct(name, quantity, price);

            //Теперь проверяем
            assertNotNull(product, "Товар должен быть создан.");
            assertEquals(name, product.getName(), "Название должно совпадать.");
            assertEquals(quantity, product.getAvailableQuantity(),"Количество должно совпадать");
            assertEquals(0, product.getReservedQuantity(), "Резерв должен быть 0 при создании.");
            assertEquals(price, product.getPrice(), "Цена должна совпадать.");
        }

        @Test
        @DisplayName("Создаем товар с нулевым количеством.")
        void shouldCreateProductWithZeroQuantity() {

            //Данные
            String name = "IPhone 17Pro";
            Integer quantity = 0;
            BigDecimal price = new BigDecimal("125000.00");

            //Делаем действие
            Product product = Product.createProduct(name, quantity, price);

            //Проверяем
            assertEquals(0, product.getAvailableQuantity(), "В данном тесте количество товара должно быть 0.");
            assertFalse(product.isInStock(), "Товар не должен быть в наличии.");

        }

        //Проверяем методы валидаций перед созданием товара

        @Test
        @DisplayName("Выбросить исключение, при пустом наименовании.")
        void shouldThrowExceptionWhenNameIsBlank() {

            //Готовим данные
            String name = "";
            Integer quantity = 10;
            BigDecimal price = new BigDecimal("125.00");

            //Делаем действие
            IllegalArgumentException exception = assertThrows(
                    IllegalArgumentException.class,
                    () -> Product.createProduct(name, quantity, price),
                    "Здесь должно быть исключение."
            );

            assertTrue(exception.getMessage().contains("Название"),
                    "Название товара не может быть пустым");

        }

        @Test
        @DisplayName("Выбросить исключении при null названии.")
        void shouldThrowExceptionWhenNameIsNull() {
            BigDecimal price = new BigDecimal("125.00");
            assertThrows(IllegalArgumentException.class,
                    () -> Product.createProduct(null, 10, price));
        }

        @Test
        @DisplayName("Выбросить исключение при отрицательном количестве.")
        void shouldThrowExceptionWhenQuantityIsNegative() {
            BigDecimal price = new BigDecimal("125.00");
            assertThrows(IllegalArgumentException.class,
                    () -> Product.createProduct("Honor 9", -10, price));
        }

        @Test
        @DisplayName("Выбросить исключение при нулевой цене.")
        void shouldThrowExceptionWhenPriceIsZero() {
            BigDecimal price = BigDecimal.ZERO;
            assertThrows(IllegalArgumentException.class,
                    () -> Product.createProduct("Honor 9", 10, price));
        }

        @Test
        @DisplayName("Выбросить исключение при отрицательной цене.")
        void shouldThrowExceptionWhenPriceIsNegative() {
            BigDecimal price = new BigDecimal("-125.00");
            assertThrows(IllegalArgumentException.class,
                    () -> Product.createProduct("Honor 9", 10, price));
        }

        @Test
        @DisplayName("Выбросить исключение при null цене.")
        void shouldThrowExceptionWhenPriceIsNull() {
            assertThrows(IllegalArgumentException.class,
                    () -> Product.createProduct("Honor 9", 10, null));
        }

        @Test
        @DisplayName("Выбросить исключение при цене с более чем 2-х знаками после запятой.")
        void shouldThrowsExceptionWhenPriceHasMoreThanTwoDecimalPlaces() {
            BigDecimal price = new BigDecimal("125.456");
            assertThrows(IllegalArgumentException.class,
                    () -> Product.createProduct("Honor 9", 10, price));
        }
    }

    // Тестирование остальных методов класса

    @Nested
    @DisplayName("Бизнес-методы")
    class BusinessMethodsTests {

        @Test
        @DisplayName("Метод isInStock должен вернуть true, если количество больше нуля.")
        void shouldReturnTrueWhenIsInStock() {
            BigDecimal price = new BigDecimal("125.00");
            Product product = Product.createProduct("Asus Zen", 10, price);
            assertTrue(product.isInStock());
        }

        @Test
        @DisplayName("Метод isInStock должен вернуть false, если количество == 0.")
        void shouldReturnFalseForIsInStock() {
            BigDecimal price = new BigDecimal("125.00");
            Product product = Product.createProduct("Asus Zen", 0, price);
            assertFalse(product.isInStock());
        }

        @Test
        @DisplayName("Метод hasEnoughStock() должен вернуть true, если запрошенное количество <= available")
        void shouldReturnTrueForHasEnoughStock() {
            BigDecimal price = new BigDecimal("125.00");
            Product product = Product.createProduct("Asus Zen", 10, price);

            assertTrue(product.hasEnoughStock(10), "Ровно столько, сколько нужно.");
            assertTrue(product.hasEnoughStock(5), "Меньше, чем есть.");
            assertTrue(product.hasEnoughStock(1), "Минимальное количество.");
        }

        @Test
        @DisplayName("Метод hasEnoughStock() должен вернуть false, если запрошенное количество > available")
        void shouldReturnFalseForHasEnoughStock() {

            BigDecimal price = new BigDecimal("125.00");
            Product product = Product.createProduct("Asus Zen", 10, price);

            assertFalse(product.hasEnoughStock(11), "Больше, чем есть");
            assertFalse(product.hasEnoughStock(100), "Намного больше");
        }

        @Test
        @DisplayName("Метод getTotalQuantity() вернет сумму available + reserved")
        void shouldReturnTotalQuantity() {
            BigDecimal price = new BigDecimal("125.00");
            Product product = Product.createProduct("Asus Zen", 10, price);
            assertEquals(10, product.getTotalQuantity());
        }

        @Test
        @DisplayName("Метод isOutOfStock() вернет true, когда оба количества = 0")
        void shouldReturnTrueForIsOutOfStock() {
            BigDecimal price = new BigDecimal("125.00");
            Product product = Product.createProduct("Asus Zen", 0, price);
            assertTrue(product.isOutOfStock());
        }

        @Test
        @DisplayName("Метод isOutOfStock() вернет false, когда есть доступный товар")
        void shouldReturnFalseForIsOutOfStock() {
            Product product = Product.createProduct("iPhone", 5, new BigDecimal("100.00"));
            assertFalse(product.isOutOfStock());
        }

    }

}
