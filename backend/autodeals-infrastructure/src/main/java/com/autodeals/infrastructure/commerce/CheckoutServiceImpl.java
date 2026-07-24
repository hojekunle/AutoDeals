package com.autodeals.infrastructure.commerce;

import com.autodeals.application.dto.CheckoutRequest;
import com.autodeals.application.dto.OrderDto;
import com.autodeals.application.dto.ReceiptDto;
import com.autodeals.application.exception.DomainException;
import com.autodeals.application.exception.NotFoundException;
import com.autodeals.application.exception.UnauthorizedException;
import com.autodeals.application.port.CartRepository;
import com.autodeals.application.port.OrderRepository;
import com.autodeals.application.port.UserRepository;
import com.autodeals.application.service.CheckoutService;
import com.autodeals.domain.entity.Cart;
import com.autodeals.domain.entity.CartItem;
import com.autodeals.domain.entity.Order;
import com.autodeals.domain.entity.OrderItem;
import com.autodeals.domain.entity.User;
import com.autodeals.domain.entity.VehicleListing;
import com.autodeals.domain.enums.OrderStatus;
import com.autodeals.infrastructure.mail.EmailService;
import com.autodeals.infrastructure.mapper.DtoMapper;
import com.autodeals.infrastructure.payment.StripePaymentService;
import com.stripe.model.PaymentIntent;
import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CheckoutServiceImpl implements CheckoutService {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final CartRepository cartRepository;
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final StripePaymentService stripePaymentService;
    private final EmailService emailService;
    private final DtoMapper mapper;

    public CheckoutServiceImpl(CartRepository cartRepository,
                               OrderRepository orderRepository,
                               UserRepository userRepository,
                               StripePaymentService stripePaymentService,
                               EmailService emailService,
                               DtoMapper mapper) {
        this.cartRepository = cartRepository;
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.stripePaymentService = stripePaymentService;
        this.emailService = emailService;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public OrderDto checkout(UUID buyerId, CheckoutRequest request) {
        User buyer = userRepository.findById(buyerId)
                .orElseThrow(() -> new NotFoundException("User", buyerId));
        Cart cart = cartRepository.findByBuyerId(buyerId)
                .orElseThrow(() -> new DomainException("Cart is empty"));
        if (cart.isEmpty()) {
            throw new DomainException("Cart is empty");
        }

        Order order = new Order(buyer);
        order.setShippingAddress(
                request.getShippingLine1(),
                request.getShippingLine2(),
                request.getShippingCity(),
                request.getShippingRegion(),
                request.getShippingPostcode(),
                request.getShippingCountry()
        );

        for (CartItem item : cart.getItems()) {
            VehicleListing listing = item.getListing();
            if (!listing.isActive()) {
                throw new DomainException("Listing is no longer available: " + listing.getTitle());
            }
            order.addItem(listing, item.getQuantity(), item.getUnitPrice());
        }

        order.applyEscrowPricing();
        Order saved = orderRepository.save(order);

        // Charge deposit + service charge only (escrow), not the full vehicle price
        PaymentIntent intent = stripePaymentService.createPaymentIntent(
                saved.getAmountDueNow(), "gbp", saved.getId().toString(), buyer.getEmail());
        saved.setStripePaymentIntentId(intent.getId());
        saved = orderRepository.save(saved);

        // Keep cart until deposit is confirmed so the buyer still sees the vehicle
        // during payment. Cleared in confirmPayment().

        return mapper.toDto(saved);
    }

    @Override
    @Transactional
    public OrderDto confirmPayment(String stripePaymentIntentId) {
        Order order = orderRepository.findByStripePaymentIntentId(stripePaymentIntentId)
                .orElseThrow(() -> new NotFoundException("Order for payment", stripePaymentIntentId));

        PaymentIntent intent = stripePaymentService.confirmPaymentIntent(stripePaymentIntentId);
        if (!"succeeded".equals(intent.getStatus()) && !stripePaymentIntentId.startsWith("pi_stub_")) {
            throw new DomainException("Payment not succeeded: " + intent.getStatus());
        }

        String receiptNumber = generateReceiptNumber();
        order.markDepositPaid(stripePaymentIntentId, receiptNumber);

        // Reserve vehicles — remove from cars for sale
        for (OrderItem item : order.getItems()) {
            item.getListing().reserve();
        }

        Order saved = orderRepository.save(order);

        cartRepository.findByBuyerId(saved.getBuyer().getId()).ifPresent(cart -> {
            cart.clear();
            cartRepository.save(cart);
        });

        ReceiptDto receipt = mapper.toReceipt(saved);
        emailService.sendDepositConfirmation(saved, receipt);
        notifySellersDepositPaid(saved);

        return mapper.toDto(saved);
    }

    @Override
    @Transactional
    public OrderDto confirmRemainder(UUID orderId, UUID requesterId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new NotFoundException("Order", orderId));
        if (!order.getBuyer().getId().equals(requesterId)) {
            throw new UnauthorizedException("Only the buyer can pay the remainder");
        }
        if (order.getStatus() != OrderStatus.DEPOSIT_PAID && order.getStatus() != OrderStatus.PAID) {
            throw new DomainException("Order is not awaiting remainder payment");
        }

        PaymentIntent intent = stripePaymentService.createPaymentIntent(
                order.getRemainderAmount(), "gbp", order.getId().toString() + "-remainder",
                order.getBuyer().getEmail());
        PaymentIntent confirmed = stripePaymentService.confirmPaymentIntent(intent.getId());
        if (!"succeeded".equals(confirmed.getStatus()) && !intent.getId().startsWith("pi_stub_")) {
            throw new DomainException("Remainder payment failed: " + confirmed.getStatus());
        }

        order.markRemainderPaid(intent.getId());
        order.markHandoverNotified();
        for (OrderItem item : order.getItems()) {
            item.getListing().markSold();
        }
        Order saved = orderRepository.save(order);

        emailService.sendHandoverReady(saved);
        notifySellersHandover(saved);

        return mapper.toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public OrderDto getOrder(UUID orderId, UUID requesterId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new NotFoundException("Order", orderId));
        if (!order.getBuyer().getId().equals(requesterId)) {
            throw new UnauthorizedException("Not your order");
        }
        return mapper.toDto(order);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderDto> getOrdersForBuyer(UUID buyerId) {
        return orderRepository.findByBuyerId(buyerId).stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public ReceiptDto getReceipt(String receiptNumber, UUID requesterId) {
        Order order = orderRepository.findByReceiptNumber(receiptNumber)
                .orElseThrow(() -> new NotFoundException("Receipt", receiptNumber));
        if (!order.getBuyer().getId().equals(requesterId)) {
            throw new UnauthorizedException("Not your receipt");
        }
        return mapper.toReceipt(order);
    }

    private void notifySellersDepositPaid(Order order) {
        for (OrderItem item : order.getItems()) {
            User seller = item.getListing().getSeller();
            if (seller != null && seller.getEmail() != null) {
                emailService.sendSellerDepositNotice(seller.getEmail(), order, item.getListing().getTitle());
            }
        }
    }

    private void notifySellersHandover(Order order) {
        for (OrderItem item : order.getItems()) {
            User seller = item.getListing().getSeller();
            if (seller != null && seller.getEmail() != null) {
                emailService.sendSellerHandoverNotice(seller.getEmail(), order, item.getListing().getTitle());
            }
        }
    }

    private String generateReceiptNumber() {
        String date = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
        int suffix = 1000 + RANDOM.nextInt(9000);
        return "AD-" + date + "-" + suffix;
    }
}
