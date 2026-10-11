
package com.campustrade.campus_trade.payment;

import java.io.Serializable;
import java.math.BigDecimal;

public class MockPaymentOrder implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String orderId;
    private final Long itemId;
    private final String itemTitle;
    private final BigDecimal amount;
    private String status;

    public MockPaymentOrder(
            String orderId,
            Long itemId,
            String itemTitle,
            BigDecimal amount,
            String status) {

        this.orderId = orderId;
        this.itemId = itemId;
        this.itemTitle = itemTitle;
        this.amount = amount;
        this.status = status;
    }

    public String getOrderId() {
        return orderId;
    }

    public Long getItemId() {
        return itemId;
    }

    public String getItemTitle() {
        return itemTitle;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
