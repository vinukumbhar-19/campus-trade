
package com.campustrade.campus_trade.service;

import com.campustrade.campus_trade.model.Item;
import com.campustrade.campus_trade.payment.MockPaymentOrder;
import com.campustrade.campus_trade.payment.PaymentGateway;
import com.campustrade.campus_trade.repository.ItemRepository;

import jakarta.servlet.http.HttpSession;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

@Service
public class MockPaymentService {

    private static final String SESSION_ORDER =
            "campusTrade.mockPendingOrder";

    private final ItemRepository itemRepository;
    private final PaymentGateway paymentGateway;

    public MockPaymentService(
            ItemRepository itemRepository,
            PaymentGateway paymentGateway) {

        this.itemRepository = itemRepository;
        this.paymentGateway = paymentGateway;
    }

    public MockPaymentOrder createOrder(
            Long itemId,
            HttpSession session) {

        if (itemId == null || itemId <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid item ID."
            );
        }

        // Do not create a second pending order in the same session.
        Object existing = session.getAttribute(SESSION_ORDER);

        if (existing instanceof MockPaymentOrder order
                && "PENDING".equals(order.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Finish or cancel your current test order first."
            );
        }

        Item item = itemRepository.findById(itemId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Item not found."
                ));

        BigDecimal amount = readPrice(item);

        MockPaymentOrder order = paymentGateway.createOrder(
                item.getId(),
                item.getTitle(),
                amount
        );

        session.setAttribute(SESSION_ORDER, order);

        return order;
    }

    public MockPaymentOrder completeOrder(
            String orderId,
            String outcome,
            HttpSession session) {

        Object stored = session.getAttribute(SESSION_ORDER);

        if (!(stored instanceof MockPaymentOrder order)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "No test order exists in this session."
            );
        }

        if (orderId == null
                || !Objects.equals(order.getOrderId(), orderId)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Order ID does not match this session."
            );
        }

        if (!"PENDING".equals(order.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This order has already been processed."
            );
        }

        // Re-read the item so an old checkout cannot use
        // a stale or changed price.
        Item item = itemRepository.findById(order.getItemId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "The item no longer exists."
                ));

        BigDecimal currentPrice = readPrice(item);

        if (currentPrice.compareTo(order.getAmount()) != 0) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "The item price changed. Create a new test order."
            );
        }

        try {
            return paymentGateway.completeOrder(order, outcome);
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    ex.getMessage()
            );
        } catch (IllegalStateException ex) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    ex.getMessage()
            );
        }
    }

    public MockPaymentOrder getCurrentOrder(HttpSession session) {
        Object stored = session.getAttribute(SESSION_ORDER);

        if (!(stored instanceof MockPaymentOrder order)) {
            return null;
        }

        return order;
    }

    private BigDecimal readPrice(Item item) {
        BigDecimal price;

        try {
            price = new BigDecimal(
                    String.valueOf(item.getPrice())
            );
        } catch (NumberFormatException ex) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Item price is invalid."
            );
        }

        if (price.signum() <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Item price must be greater than zero."
            );
        }

        try {
            return price.setScale(2, RoundingMode.UNNECESSARY);
        } catch (ArithmeticException ex) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Item price cannot have more than two decimal places."
            );
        }
    }
}
