--liquibase splitStatements:true stripComments:false

-- Добавление текущей цены в таблицы products
-- Тип делаем NUMERIC(19, 2)

ALTER TABLE products
    ADD COLUMN price NUMERIC(19, 2) NOT NULL DEFAULT 0.00;

COMMENT ON COLUMN products.price IS 'Текущая актуальная цена товара.';

-- Также добавляем так называемвй снимок цены, для таблицы orders
-- И поля для расчета итоговой суммы, по каждой позиции, чтоб каждый раз не считать

ALTER TABLE orders
    ADD COLUMN unit_price NUMERIC(19, 2) NOT NULL DEFAULT 0.00,
    ADD COLUMN total_price NUMERIC(19, 2) NOT NULL DEFAULT 0.00;

COMMENT ON COLUMN orders.unit_price IS 'Цена за единицу товара на момент резервирования.';
COMMENT ON COLUMN orders.total_price IS 'Итоговая сумма заказа (quantity * unit_price)';