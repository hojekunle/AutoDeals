package com.autodeals.domain.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Entity
@Table(name = "carts")
public class Cart {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "buyer_id", nullable = false, unique = true)
    private User buyer;

    @OneToMany(mappedBy = "cart", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CartItem> items = new ArrayList<>();

    @Column(nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    @Column(nullable = false)
    private Instant updatedAt = Instant.now();

    protected Cart() {
    }

    public Cart(User buyer) {
        if (buyer == null) {
            throw new IllegalArgumentException("Buyer is required");
        }
        this.buyer = buyer;
    }

    public CartItem addItem(VehicleListing listing, int quantity) {
        if (listing == null) {
            throw new IllegalArgumentException("Listing is required");
        }
        if (!listing.isActive()) {
            throw new IllegalStateException("Listing is not available for purchase");
        }

        Optional<CartItem> existing = findItemByListing(listing.getId());
        if (existing.isPresent()) {
            CartItem item = existing.get();
            item.updateQuantity(item.getQuantity() + quantity);
            item.updateUnitPrice(listing.getPrice());
            touch();
            return item;
        }

        CartItem item = new CartItem(this, listing, quantity, listing.getPrice());
        items.add(item);
        touch();
        return item;
    }

    public void removeItem(UUID listingId) {
        items.removeIf(item -> item.getListing().getId().equals(listingId));
        touch();
    }

    public void updateItemQuantity(UUID listingId, int quantity) {
        CartItem item = findItemByListing(listingId)
                .orElseThrow(() -> new IllegalArgumentException("Item not found in cart"));
        item.updateQuantity(quantity);
        touch();
    }

    public void clear() {
        items.clear();
        touch();
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public int itemCount() {
        return items.stream().mapToInt(CartItem::getQuantity).sum();
    }

    public BigDecimal subtotal() {
        return items.stream()
                .map(CartItem::lineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    public Optional<CartItem> findItemByListing(UUID listingId) {
        return items.stream()
                .filter(item -> item.getListing().getId().equals(listingId))
                .findFirst();
    }

    private void touch() {
        this.updatedAt = Instant.now();
    }

    @PreUpdate
    void onUpdate() {
        touch();
    }

    public UUID getId() {
        return id;
    }

    public User getBuyer() {
        return buyer;
    }

    public List<CartItem> getItems() {
        return items;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
