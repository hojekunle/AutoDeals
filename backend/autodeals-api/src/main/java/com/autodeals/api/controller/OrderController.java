package com.autodeals.api.controller;

import com.autodeals.application.dto.OrderDto;
import com.autodeals.application.dto.ReceiptDto;
import com.autodeals.application.service.CheckoutService;
import java.util.List;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final CheckoutService checkoutService;

    public OrderController(CheckoutService checkoutService) {
        this.checkoutService = checkoutService;
    }

    @GetMapping
    public ResponseEntity<List<OrderDto>> myOrders(Authentication auth) {
        return ResponseEntity.ok(checkoutService.getOrdersForBuyer(UUID.fromString(auth.getName())));
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderDto> get(@PathVariable UUID id, Authentication auth) {
        return ResponseEntity.ok(checkoutService.getOrder(id, UUID.fromString(auth.getName())));
    }

    @GetMapping("/receipts/{receiptNumber}")
    public ResponseEntity<ReceiptDto> receipt(@PathVariable String receiptNumber, Authentication auth) {
        return ResponseEntity.ok(checkoutService.getReceipt(receiptNumber, UUID.fromString(auth.getName())));
    }
}
