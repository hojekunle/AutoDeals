package com.autodeals.api.controller;

import com.autodeals.application.dto.CartDto;
import com.autodeals.application.service.CartService;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping
    public ResponseEntity<CartDto> get(Authentication auth) {
        return ResponseEntity.ok(cartService.getOrCreateCart(UUID.fromString(auth.getName())));
    }

    @PostMapping("/items")
    public ResponseEntity<CartDto> add(@RequestBody AddItemRequest request, Authentication auth) {
        return ResponseEntity.ok(cartService.addItem(
                UUID.fromString(auth.getName()), request.listingId(),
                request.quantity() != null ? request.quantity() : 1));
    }

    @PutMapping("/items/{listingId}")
    public ResponseEntity<CartDto> update(@PathVariable UUID listingId,
                                          @RequestBody UpdateQtyRequest request,
                                          Authentication auth) {
        return ResponseEntity.ok(cartService.updateItemQuantity(
                UUID.fromString(auth.getName()), listingId, request.quantity()));
    }

    @DeleteMapping("/items/{listingId}")
    public ResponseEntity<CartDto> remove(@PathVariable UUID listingId, Authentication auth) {
        return ResponseEntity.ok(cartService.removeItem(UUID.fromString(auth.getName()), listingId));
    }

    @DeleteMapping
    public ResponseEntity<Void> clear(Authentication auth) {
        cartService.clearCart(UUID.fromString(auth.getName()));
        return ResponseEntity.noContent().build();
    }

    public record AddItemRequest(@NotNull UUID listingId, @Min(1) Integer quantity) {
    }

    public record UpdateQtyRequest(@Min(1) int quantity) {
    }
}
