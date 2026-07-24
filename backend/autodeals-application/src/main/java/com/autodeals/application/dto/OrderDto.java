package com.autodeals.application.dto;

import com.autodeals.domain.enums.OrderStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class OrderDto {

    private UUID id;
    private UUID buyerId;
    private String buyerEmail;
    private OrderStatus status;
    private BigDecimal subtotal;
    private BigDecimal commissionAmount;
    private BigDecimal platformFee;
    private BigDecimal taxAmount;
    private BigDecimal totalAmount;
    private BigDecimal serviceCharge;
    private BigDecimal depositAmount;
    private BigDecimal remainderAmount;
    private BigDecimal amountDueNow;
    private String stripePaymentIntentId;
    private String receiptNumber;
    private Instant depositPaidAt;
    private Instant remainderPaidAt;
    private Instant handoverNotifiedAt;
    private String shippingLine1;
    private String shippingLine2;
    private String shippingCity;
    private String shippingRegion;
    private String shippingPostcode;
    private String shippingCountry;
    private List<OrderItemDto> items = new ArrayList<>();
    private Instant createdAt;
    private Instant paidAt;

    public OrderDto() {
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getBuyerId() {
        return buyerId;
    }

    public void setBuyerId(UUID buyerId) {
        this.buyerId = buyerId;
    }

    public String getBuyerEmail() {
        return buyerEmail;
    }

    public void setBuyerEmail(String buyerEmail) {
        this.buyerEmail = buyerEmail;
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

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }

    public BigDecimal getCommissionAmount() {
        return commissionAmount;
    }

    public void setCommissionAmount(BigDecimal commissionAmount) {
        this.commissionAmount = commissionAmount;
    }

    public BigDecimal getPlatformFee() {
        return platformFee;
    }

    public void setPlatformFee(BigDecimal platformFee) {
        this.platformFee = platformFee;
    }

    public BigDecimal getTaxAmount() {
        return taxAmount;
    }

    public void setTaxAmount(BigDecimal taxAmount) {
        this.taxAmount = taxAmount;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public BigDecimal getServiceCharge() {
        return serviceCharge;
    }

    public void setServiceCharge(BigDecimal serviceCharge) {
        this.serviceCharge = serviceCharge;
    }

    public BigDecimal getDepositAmount() {
        return depositAmount;
    }

    public void setDepositAmount(BigDecimal depositAmount) {
        this.depositAmount = depositAmount;
    }

    public BigDecimal getRemainderAmount() {
        return remainderAmount;
    }

    public void setRemainderAmount(BigDecimal remainderAmount) {
        this.remainderAmount = remainderAmount;
    }

    public BigDecimal getAmountDueNow() {
        return amountDueNow;
    }

    public void setAmountDueNow(BigDecimal amountDueNow) {
        this.amountDueNow = amountDueNow;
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

    public void setReceiptNumber(String receiptNumber) {
        this.receiptNumber = receiptNumber;
    }

    public String getShippingLine1() {
        return shippingLine1;
    }

    public void setShippingLine1(String shippingLine1) {
        this.shippingLine1 = shippingLine1;
    }

    public String getShippingLine2() {
        return shippingLine2;
    }

    public void setShippingLine2(String shippingLine2) {
        this.shippingLine2 = shippingLine2;
    }

    public String getShippingCity() {
        return shippingCity;
    }

    public void setShippingCity(String shippingCity) {
        this.shippingCity = shippingCity;
    }

    public String getShippingRegion() {
        return shippingRegion;
    }

    public void setShippingRegion(String shippingRegion) {
        this.shippingRegion = shippingRegion;
    }

    public String getShippingPostcode() {
        return shippingPostcode;
    }

    public void setShippingPostcode(String shippingPostcode) {
        this.shippingPostcode = shippingPostcode;
    }

    public String getShippingCountry() {
        return shippingCountry;
    }

    public void setShippingCountry(String shippingCountry) {
        this.shippingCountry = shippingCountry;
    }

    public List<OrderItemDto> getItems() {
        return items;
    }

    public void setItems(List<OrderItemDto> items) {
        this.items = items != null ? items : new ArrayList<>();
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getPaidAt() {
        return paidAt;
    }

    public void setPaidAt(Instant paidAt) {
        this.paidAt = paidAt;
    }

    public Instant getDepositPaidAt() {
        return depositPaidAt;
    }

    public void setDepositPaidAt(Instant depositPaidAt) {
        this.depositPaidAt = depositPaidAt;
    }

    public Instant getRemainderPaidAt() {
        return remainderPaidAt;
    }

    public void setRemainderPaidAt(Instant remainderPaidAt) {
        this.remainderPaidAt = remainderPaidAt;
    }

    public Instant getHandoverNotifiedAt() {
        return handoverNotifiedAt;
    }

    public void setHandoverNotifiedAt(Instant handoverNotifiedAt) {
        this.handoverNotifiedAt = handoverNotifiedAt;
    }

    public static class OrderItemDto {
        private UUID id;
        private UUID listingId;
        private String titleSnapshot;
        private int quantity;
        private BigDecimal unitPrice;
        private BigDecimal lineTotal;

        public OrderItemDto() {
        }

        public UUID getId() {
            return id;
        }

        public void setId(UUID id) {
            this.id = id;
        }

        public UUID getListingId() {
            return listingId;
        }

        public void setListingId(UUID listingId) {
            this.listingId = listingId;
        }

        public String getTitleSnapshot() {
            return titleSnapshot;
        }

        public void setTitleSnapshot(String titleSnapshot) {
            this.titleSnapshot = titleSnapshot;
        }

        public int getQuantity() {
            return quantity;
        }

        public void setQuantity(int quantity) {
            this.quantity = quantity;
        }

        public BigDecimal getUnitPrice() {
            return unitPrice;
        }

        public void setUnitPrice(BigDecimal unitPrice) {
            this.unitPrice = unitPrice;
        }

        public BigDecimal getLineTotal() {
            return lineTotal;
        }

        public void setLineTotal(BigDecimal lineTotal) {
            this.lineTotal = lineTotal;
        }
    }
}
