package com.autodeals.infrastructure.persistence;

import com.autodeals.application.port.CartRepository;
import com.autodeals.domain.entity.Cart;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class CartRepositoryAdapter implements CartRepository {

    private final JpaCartRepository jpa;

    public CartRepositoryAdapter(JpaCartRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Cart save(Cart cart) {
        return jpa.save(cart);
    }

    @Override
    public Optional<Cart> findById(UUID id) {
        return jpa.findById(id);
    }

    @Override
    public Optional<Cart> findByBuyerId(UUID buyerId) {
        return jpa.findByBuyerId(buyerId);
    }

    @Override
    public void delete(Cart cart) {
        jpa.delete(cart);
    }
}
