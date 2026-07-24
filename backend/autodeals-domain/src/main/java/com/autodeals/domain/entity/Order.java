package com.autodeals.domain.entity;

import com.autodeals.domain.enums.OrderStatus;
import com.autodeals.domain.service.FeeSchedule;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "orders", indexes = {
        @Index(name = "idx_order_buyer", columnList = "buyer_id"),
        @Index(name = "idx_order_status", columnList = "status"),
        @Index(name = "idx_order_receipt", columnList = "receiptNumber")
})
public class Order {

    public static final BigDecimal DEFAULT_PLATFORM_FEE_PERCENT = new BigDecimal("2.50");
    public static final BigDecimal DEFAULT_TAX_PERCENT = new BigDecimal("20.00");

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "buyer_id", nullable = false)
    private User buyer;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private OrderStatus status = OrderStatus.PENDING_DEPOSIT;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal subtotal = BigDecimal.ZERO;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal commissionAmount = BigDecimal.ZERO;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal platformFee = BigDecimal.ZERO;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal taxAmount = BigDecimal.ZERO;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal totalAmount = BigDecimal.ZERO;

    /** Flat AutoDeals service charge (tiered by vehicle value). */
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal serviceCharge = BigDecimal.ZERO;

    /** Escrow deposit paid up-front (same tier table as service charge). */
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal depositAmount = BigDecimal.ZERO;

    /** Vehicle price minus deposit — due when buyer and seller meet. */
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal remainderAmount = BigDecimal.ZERO;

    /** What Stripe charges now: deposit + service charge. */
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amountDueNow = BigDecimal.ZERO;

    @Column(length = 100)
    private String stripeRemainderPaymentIntentId;

    private Instant depositPaidAt;
    private Instant remainderPaidAt;
    private Instant handoverNotifiedAt;

    @Column(length = 100)
    private String stripePaymentIntentId;

    @Column(unique = true, length = 40)
    private String receiptNumber;

    @Column(length = 200)
    private String shippingLine1;

    @Column(length = 200)
    private String shippingLine2;

    @Column(length = 100)
    private String shippingCity;

    @Column(length = 100)
    private String shippingRegion;

    @Column(length = 20)
    private String shippingPostcode;

    @Column(length = 2)
    private String shippingCountry = "GB";

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> items = new ArrayList<>();

    @Column(nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    private Instant paidAt;

    protected Order() {
    }

    public Order(User buyer) {
        if (buyer == null) {
            throw new IllegalArgumentException("Buyer is required");
        }
        this.buyer = buyer;
    }

    public OrderItem addItem(VehicleListing listing, int quantity, BigDecimal unitPrice) {
        OrderItem item = new OrderItem(this, listing, quantity, unitPrice);
        items.add(item);
        applyEscrowPricing();
        return item;
    }

    /**
     * Escrow pricing: flat service charge + deposit by vehicle value; remainder due at handover.
     * Tax is not applied on top — fees are inclusive flat rates per T&amp;Cs.
     */
    public void applyEscrowPricing() {
        this.subtotal = items.stream()
                .map(OrderItem::getLineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);

        this.serviceCharge = FeeSchedule.serviceChargeFor(this.subtotal);
        this.depositAmount = FeeSchedule.depositFor(this.subtotal);
        this.remainderAmount = this.subtotal.subtract(this.depositAmount).max(BigDecimal.ZERO)
                .setScale(2, RoundingMode.HALF_UP);
        this.platformFee = this.serviceCharge;
        this.commissionAmount = this.serviceCharge;
        this.taxAmount = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        this.amountDueNow = this.depositAmount.add(this.serviceCharge).setScale(2, RoundingMode.HALF_UP);
        this.totalAmount = this.subtotal.add(this.serviceCharge).setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * @deprecated Prefer {@link #applyEscrowPricing()} — kept for older call sites.
     */
    public void recalculateTotals(BigDecimal feePercent, BigDecimal minFee, BigDecimal maxFee, BigDecimal taxPercent) {
        applyEscrowPricing();
    }

    public void applyFeeConfig(PlatformFeeConfig config) {
        applyEscrowPricing();
    }

    public void setShippingAddress(String line1, String line2, String city,
                                   String region, String postcode, String country) {
        this.shippingLine1 = line1;
        this.shippingLine2 = line2;
        this.shippingCity = city;
        this.shippingRegion = region;
        this.shippingPostcode = postcode;
        this.shippingCountry = country != null ? country : "GB";
    }

    public void markDepositPaid(String stripePaymentIntentId, String receiptNumber) {
        if (status != OrderStatus.PENDING_DEPOSIT && status != OrderStatus.PENDING_PAYMENT) {
            throw new IllegalStateException("Only pending-deposit orders can accept a deposit");
        }
        this.status = OrderStatus.DEPOSIT_PAID;
        this.stripePaymentIntentId = stripePaymentIntentId;
        this.receiptNumber = receiptNumber;
        this.depositPaidAt = Instant.now();
        this.paidAt = this.depositPaidAt;
    }

    /** @deprecated use {@link #markDepositPaid} */
    public void markPaid(String stripePaymentIntentId, String receiptNumber) {
        markDepositPaid(stripePaymentIntentId, receiptNumber);
    }

    public void markRemainderPaid(String stripePaymentIntentId) {
        if (status != OrderStatus.DEPOSIT_PAID && status != OrderStatus.PAID) {
            throw new IllegalStateException("Remainder can only be paid after deposit");
        }
        this.stripeRemainderPaymentIntentId = stripePaymentIntentId;
        this.remainderPaidAt = Instant.now();
        this.status = OrderStatus.COMPLETED;
    }

    public void markHandoverNotified() {
        this.handoverNotifiedAt = Instant.now();
    }

    public void markProcessing() {
        if (status != OrderStatus.DEPOSIT_PAID && status != OrderStatus.PAID) {
            throw new IllegalStateException("Only deposit-paid orders can move to processing");
        }
        this.status = OrderStatus.PROCESSING;
    }

    public void complete() {
        if (status != OrderStatus.DEPOSIT_PAID && status != OrderStatus.PROCESSING && status != OrderStatus.PAID) {
            throw new IllegalStateException("Order cannot be completed from status " + status);
        }
        this.status = OrderStatus.COMPLETED;
    }

    public void cancel() {
        if (status == OrderStatus.COMPLETED || status == OrderStatus.REFUNDED) {
            throw new IllegalStateException("Cannot cancel a completed or refunded order");
        }
        this.status = OrderStatus.CANCELLED;
    }

    public void refund() {
        if (status != OrderStatus.DEPOSIT_PAID && status != OrderStatus.PAID && status != OrderStatus.PROCESSING
                && status != OrderStatus.COMPLETED && status != OrderStatus.DISPUTED) {
            throw new IllegalStateException("Order cannot be refunded from status " + status);
        }
        this.status = OrderStatus.REFUNDED;
    }

    public void markDisputed() {
        this.status = OrderStatus.DISPUTED;
    }

    public UUID getId() {
        return id;
    }

    public User getBuyer() {
        return buyer;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public BigDecimal getCommissionAmount() {
        return commissionAmount;
    }

    public BigDecimal getPlatformFee() {
        return platformFee;
    }

    public BigDecimal getTaxAmount() {
        return taxAmount;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public BigDecimal getServiceCharge() {
        return serviceCharge;
    }

    public BigDecimal getDepositAmount() {
        return depositAmount;
    }

    public BigDecimal getRemainderAmount() {
        return remainderAmount;
    }

    public BigDecimal getAmountDueNow() {
        return amountDueNow;
    }

    public String getStripeRemainderPaymentIntentId() {
        return stripeRemainderPaymentIntentId;
    }

    public Instant getDepositPaidAt() {
        return depositPaidAt;
    }

    public Instant getRemainderPaidAt() {
        return remainderPaidAt;
    }

    public Instant getHandoverNotifiedAt() {
        return handoverNotifiedAt;
    }

    public String getStripePaymentIntentId() {
        return stripePaymentIntentId;
    }

    public void setStripePaymentIntentId(String stripePaymentIntentId) {
        this.stripePaymentIntentId = stripePaymentIntentId;
    }

    public String getReceiptNumber() {
        return receiptNumber;
    }

    public String getShippingLine1() {
        return shippingLine1;
    }

    public String getShippingLine2() {
        return shippingLine2;
    }

    public String getShippingCity() {
        return shippingCity;
    }

    public String getShippingRegion() {
        return shippingRegion;
    }

    public String getShippingPostcode() {
        return shippingPostcode;
    }

    public String getShippingCountry() {
        return shippingCountry;
    }

    public List<OrderItem> getItems() {
        return items;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getPaidAt() {
        return paidAt;
    }
}
