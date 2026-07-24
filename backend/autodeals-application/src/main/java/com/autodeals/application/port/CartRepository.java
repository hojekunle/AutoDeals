package com.autodeals.application.port;

import com.autodeals.domain.entity.Cart;
import java.util.Optional;
import java.util.UUID;

public interface CartRepository {

    Cart save(Cart cart);

    Optional<Cart> findById(UUID id);

    Optional<Cart> findByBuyerId(UUID buyerId);

    void delete(Cart cart);
}
