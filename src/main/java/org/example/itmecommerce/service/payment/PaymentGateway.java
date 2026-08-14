package org.example.itmecommerce.service.payment;

import java.math.BigDecimal;

/**
 * Интерфейс платежного шлюза
 * Нужен для абстракции платежного провайдера, чтоб можно быор подключать различных
 * провайдеров, без изменения бизнес логики
 */
public interface PaymentGateway {
    /**
     * Обработка платежа за заказ
     * true если платеж прошел успешно и false в противном случае
     * orderId - ID заказа
     * amount - сумма заказа
     */
    boolean process(Long orderId, BigDecimal amount);
}
