
package com.campustrade.campus_trade.controller;

import com.campustrade.campus_trade.model.Item;
import com.campustrade.campus_trade.payment.MockPaymentOrder;
import com.campustrade.campus_trade.repository.ItemRepository;
import com.campustrade.campus_trade.service.MockPaymentService;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Controller
@Validated
public class MockPaymentController {

    private final MockPaymentService paymentService;
    private final ItemRepository itemRepository;

    public MockPaymentController(
            MockPaymentService paymentService,
            ItemRepository itemRepository) {

        this.paymentService = paymentService;
        this.itemRepository = itemRepository;
    }

    @GetMapping("/payments/checkout")
    public String checkout(
            @RequestParam @NotNull @Positive Long itemId,
            Model model) {

        Item item = itemRepository.findById(itemId)
                .orElseThrow(() ->
                        new org.springframework.web.server.ResponseStatusException(
                                org.springframework.http.HttpStatus.NOT_FOUND,
                                "Item not found."
                        ));

        model.addAttribute("item", item);

        return "payment";
    }

    @PostMapping("/api/payments/create-order")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> createOrder(
            @Valid @RequestBody CreateOrderRequest request,
            HttpSession session) {

        MockPaymentOrder order = paymentService.createOrder(
                request.itemId(),
                session
        );

        return ResponseEntity.ok(Map.of(
                "testMode", true,
                "orderId", order.getOrderId(),
                "itemId", order.getItemId(),
                "itemTitle", order.getItemTitle(),
                "amount", order.getAmount(),
                "currency", "INR",
                "status", order.getStatus()
        ));
    }

    @PostMapping("/api/payments/mock/complete")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> completeOrder(
            @Valid @RequestBody CompletePaymentRequest request,
            HttpSession session) {

        MockPaymentOrder order = paymentService.completeOrder(
                request.orderId(),
                request.outcome(),
                session
        );

        return ResponseEntity.ok(Map.of(
                "testMode", true,
                "orderId", order.getOrderId(),
                "itemTitle", order.getItemTitle(),
                "amount", order.getAmount(),
                "currency", "INR",
                "status", order.getStatus(),
                "message", getMessage(order.getStatus())
        ));
    }

    private String getMessage(String status) {
        return switch (status) {
            case "SIMULATED_SUCCESS" ->
                    "Simulated success. No real payment was made.";
            case "SIMULATED_FAILURE" ->
                    "Simulated failure. No real payment was made.";
            case "SIMULATED_CANCELLED" ->
                    "Simulated cancellation. No real payment was made.";
            default -> "Test order processed.";
        };
    }

    public record CreateOrderRequest(
            @NotNull @Positive Long itemId
    ) {}

    public record CompletePaymentRequest(
            @NotBlank String orderId,
            @NotBlank String outcome
    ) {}
}
