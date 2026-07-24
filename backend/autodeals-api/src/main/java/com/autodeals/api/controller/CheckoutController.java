package com.autodeals.api.controller;

import com.autodeals.application.dto.CheckoutRequest;
import com.autodeals.application.dto.OrderDto;
import com.autodeals.application.service.CheckoutService;
import jakarta.validation.Valid;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/checkout")
public class CheckoutController {

    private final CheckoutService checkoutService;

    public CheckoutController(CheckoutService checkoutService) {
        this.checkoutService = checkoutService;
    }

    @PostMapping
    public ResponseEntity<OrderDto> checkout(@Valid @RequestBody CheckoutRequest request,
                                             Authentication auth) {
        return ResponseEntity.ok(checkoutService.checkout(UUID.fromString(auth.getName()), request));
    }

    @PostMapping("/confirm")
    public ResponseEntity<OrderDto> confirm(@RequestBody Map<String, String> body) {
        return ResponseEntity.ok(checkoutService.confirmPayment(body.get("paymentIntentId")));
    }

    @PostMapping("/{orderId}/remainder")
    public ResponseEntity<OrderDto> confirmRemainder(@PathVariable UUID orderId, Authentication auth) {
        return ResponseEntity.ok(
                checkoutService.confirmRemainder(orderId, UUID.fromString(auth.getName())));
    }
}
