--liquibase splitStatements:true stripComments:false contextSplit:;

-- Составной индекс для фоновой задачи, отмены просроченных резервов
-- Позволяет планировщику мгновенно находить старые заказы со статусом RESERVED.
CREATE INDEX idx_orders_status_created_at ON orders (status, created_at);

-- Индекс для поиска заказов по товару (нужно для админки и аналитики)
CREATE INDEX idx_orders_product_id ON orders (product_id);

-- Индекс для поиска товара по имени (если нужен будет)
CREATE INDEX idx_products_name ON products (name);