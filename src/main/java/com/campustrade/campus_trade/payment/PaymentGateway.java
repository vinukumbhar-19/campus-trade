
package com.campustrade.campus_trade.payment;

import java.math.BigDecimal;

public interface PaymentGateway {

    MockPaymentOrder createOrder(
            Long itemId,
            String itemTitle,
            BigDecimal amount
    );

    MockPaymentOrder completeOrder(
            MockPaymentOrder order,
            String outcome
    );
}
