package com.autodeals.infrastructure.commerce;

import com.autodeals.application.dto.CartDto;
import com.autodeals.application.exception.NotFoundException;
import com.autodeals.application.port.CartRepository;
import com.autodeals.application.port.UserRepository;
import com.autodeals.application.port.VehicleListingRepository;
import com.autodeals.application.service.CartService;
import com.autodeals.domain.entity.Cart;
import com.autodeals.domain.entity.User;
import com.autodeals.domain.entity.VehicleListing;
import com.autodeals.infrastructure.mapper.DtoMapper;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;
    private final UserRepository userRepository;
    private final VehicleListingRepository listingRepository;
    private final DtoMapper mapper;

    public CartServiceImpl(CartRepository cartRepository,
                           UserRepository userRepository,
                           VehicleListingRepository listingRepository,
                           DtoMapper mapper) {
        this.cartRepository = cartRepository;
        this.userRepository = userRepository;
        this.listingRepository = listingRepository;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public CartDto getOrCreateCart(UUID buyerId) {
        return mapper.toDto(findOrCreate(buyerId));
    }

    @Override
    @Transactional(readOnly = true)
    public CartDto getCart(UUID buyerId) {
        Cart cart = cartRepository.findByBuyerId(buyerId)
                .orElseThrow(() -> new NotFoundException("Cart for buyer", buyerId));
        return mapper.toDto(cart);
    }

    @Override
    @Transactional
    public CartDto addItem(UUID buyerId, UUID listingId, int quantity) {
        Cart cart = findOrCreate(buyerId);
        VehicleListing listing = listingRepository.findById(listingId)
                .orElseThrow(() -> new NotFoundException("VehicleListing", listingId));
        cart.addItem(listing, quantity);
        return mapper.toDto(cartRepository.save(cart));
    }

    @Override
    @Transactional
    public CartDto updateItemQuantity(UUID buyerId, UUID listingId, int quantity) {
        Cart cart = cartRepository.findByBuyerId(buyerId)
                .orElseThrow(() -> new NotFoundException("Cart for buyer", buyerId));
        cart.updateItemQuantity(listingId, quantity);
        return mapper.toDto(cartRepository.save(cart));
    }

    @Override
    @Transactional
    public CartDto removeItem(UUID buyerId, UUID listingId) {
        Cart cart = cartRepository.findByBuyerId(buyerId)
                .orElseThrow(() -> new NotFoundException("Cart for buyer", buyerId));
        cart.removeItem(listingId);
        return mapper.toDto(cartRepository.save(cart));
    }

    @Override
    @Transactional
    public void clearCart(UUID buyerId) {
        cartRepository.findByBuyerId(buyerId).ifPresent(cart -> {
            cart.clear();
            cartRepository.save(cart);
        });
    }

    private Cart findOrCreate(UUID buyerId) {
        return cartRepository.findByBuyerId(buyerId).orElseGet(() -> {
            User buyer = userRepository.findById(buyerId)
                    .orElseThrow(() -> new NotFoundException("User", buyerId));
            return cartRepository.save(new Cart(buyer));
        });
    }
}
