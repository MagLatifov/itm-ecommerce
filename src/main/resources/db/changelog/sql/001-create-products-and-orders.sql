--liquibase splitStatements:true stripComments:false contextSplit:;

-- Таблица товаров (склад)
CREATE TABLE products (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    available_quantity INT NOT NULL DEFAULT 0,
    reserved_quantity INT NOT NULL DEFAULT 0,

    -- Ограничение, чтобы количество не могло быть отрицательным (защищаем на уровне БД)
    CONSTRAINT chk_products_available_quantity CHECK (available_quantity >= 0),
    CONSTRAINT chk_products_reserved_quantity CHECK (reserved_quantity >= 0)
);

-- Ставим комментарии
COMMENT ON TABLE products IS 'Товары на складе';
COMMENT ON COLUMN products.available_quantity IS 'Доступно количество для покупки.';
COMMENT ON COLUMN products.reserved_quantity IS 'Количество зарезервированное в корзине.';

--- Таблица заказов
CREATE TABLE orders (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    product_id BIGINT NOT NULL,
    quantity INT NOT NULL,
    status VARCHAR(50) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_orders_product FOREIGN KEY (product_id) REFERENCES products (id) ON DELETE RESTRICT,
    CONSTRAINT chk_orders_quantity CHECK (quantity > 0)
);

COMMENT ON TABLE orders IS 'Таблица заказов пользователей.';
COMMENT ON COLUMN orders.status IS 'Статус заказа: NEW, RESERVED, PAID, CANCELLED, EXPIRED';