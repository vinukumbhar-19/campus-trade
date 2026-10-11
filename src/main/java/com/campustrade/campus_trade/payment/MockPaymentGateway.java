
package com.campustrade.campus_trade.payment;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Set;
import java.util.UUID;

@Component
public class MockPaymentGateway implements PaymentGateway {

    private static final Set<String> ALLOWED_OUTCOMES =
            Set.of("SUCCESS", "FAILURE", "CANCELLED");

    @Override
    public MockPaymentOrder createOrder(
            Long itemId,
            String itemTitle,
            BigDecimal amount) {

        String orderId = "MOCK_" +
                UUID.randomUUID().toString()
                        .replace("-", "")
                        .substring(0, 16)
                        .toUpperCase();

        return new MockPaymentOrder(
                orderId,
                itemId,
                itemTitle,
                amount,
                "PENDING"
        );
    }

    @Override
    public MockPaymentOrder completeOrder(
            MockPaymentOrder order,
            String outcome) {

        if (order == null
                || !"PENDING".equals(order.getStatus())) {
            throw new IllegalStateException(
                    "This mock order is no longer pending."
            );
        }

        if (outcome == null
                || !ALLOWED_OUTCOMES.contains(outcome)) {
            throw new IllegalArgumentException(
                    "Invalid simulated payment outcome."
            );
        }

        order.setStatus(switch (outcome) {
            case "SUCCESS" -> "SIMULATED_SUCCESS";
            case "FAILURE" -> "SIMULATED_FAILURE";
            case "CANCELLED" -> "SIMULATED_CANCELLED";
            default -> throw new IllegalArgumentException(
                    "Unsupported payment outcome."
            );
        });

        return order;
    }
}
