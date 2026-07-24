package com.autodeals.application.service;

import com.autodeals.application.dto.CartDto;
import java.util.UUID;

public interface CartService {

    CartDto getOrCreateCart(UUID buyerId);

    CartDto getCart(UUID buyerId);

    CartDto addItem(UUID buyerId, UUID listingId, int quantity);

    CartDto updateItemQuantity(UUID buyerId, UUID listingId, int quantity);

    CartDto removeItem(UUID buyerId, UUID listingId);

    void clearCart(UUID buyerId);
}
