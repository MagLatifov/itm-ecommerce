package org.example.itmecommerce.service.payment;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@Slf4j
public class SimplePaymentGateway implements PaymentGateway {

    @Override
    public boolean process(Long orderId, BigDecimal amount) {
        log.info("Имитация оплаты заказа {} на сумму {}", orderId, amount);
        //Имитируем успешную оплату
        return true;
    }
}
