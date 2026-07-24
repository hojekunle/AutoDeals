package com.autodeals.infrastructure.mapper;

import com.autodeals.application.dto.AuctionDto;
import com.autodeals.application.dto.BidDto;
import com.autodeals.application.dto.CartDto;
import com.autodeals.application.dto.OrderDto;
import com.autodeals.application.dto.ReceiptDto;
import com.autodeals.application.dto.VehicleListingDto;
import com.autodeals.domain.entity.Auction;
import com.autodeals.domain.entity.Bid;
import com.autodeals.domain.entity.Cart;
import com.autodeals.domain.entity.CartItem;
import com.autodeals.domain.entity.Order;
import com.autodeals.domain.entity.OrderItem;
import com.autodeals.domain.entity.VehicleListing;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class DtoMapper {

    public VehicleListingDto toDto(VehicleListing listing) {
        if (listing == null) {
            return null;
        }
        VehicleListingDto dto = new VehicleListingDto();
        dto.setId(listing.getId());
        if (listing.getSeller() != null) {
            dto.setSellerId(listing.getSeller().getId());
            dto.setSellerName(listing.getSeller().getFullName());
        }
        if (listing.getMake() != null) {
            dto.setMakeId(listing.getMake().getId());
            dto.setMakeName(listing.getMake().getName());
        }
        if (listing.getModel() != null) {
            dto.setModelId(listing.getModel().getId());
            dto.setModelName(listing.getModel().getName());
        }
        dto.setTitle(listing.getTitle());
        dto.setDescription(listing.getDescription());
        dto.setYear(listing.getYear());
        dto.setMileage(listing.getMileage());
        dto.setPrice(listing.getPrice());
        dto.setCurrency(listing.getCurrency());
        dto.setFuelType(listing.getFuelType());
        dto.setTransmission(listing.getTransmission());
        dto.setBodyType(listing.getBodyType());
        dto.setDoors(listing.getDoors());
        dto.setSeats(listing.getSeats());
        dto.setColour(listing.getColour());
        dto.setEngineSize(listing.getEngineSize());
        dto.setCo2Emissions(listing.getCo2Emissions());
        dto.setPreviousOwners(listing.getPreviousOwners());
        dto.setServiceHistory(listing.getServiceHistory());
        dto.setMotExpiry(listing.getMotExpiry());
        dto.setRegistration(listing.getRegistration());
        dto.setVin(listing.getVin());
        // Copy out of the Hibernate lazy collection while the session is open
        dto.setImageUrls(listing.getImageUrls() == null
                ? List.of()
                : List.copyOf(listing.getImageUrls()));
        dto.setLatitude(listing.getLatitude());
        dto.setLongitude(listing.getLongitude());
        dto.setPostcode(listing.getPostcode());
        dto.setCity(listing.getCity());
        dto.setRegion(listing.getRegion());
        dto.setStatus(listing.getStatus());
        dto.setViewCount(listing.getViewCount());
        dto.setFeatured(listing.isFeatured());
        dto.setCreatedAt(listing.getCreatedAt());
        dto.setUpdatedAt(listing.getUpdatedAt());
        return dto;
    }

    public AuctionDto toDto(Auction auction) {
        if (auction == null) {
            return null;
        }
        AuctionDto dto = new AuctionDto();
        dto.setId(auction.getId());
        if (auction.getListing() != null) {
            var listing = auction.getListing();
            dto.setListingId(listing.getId());
            dto.setListingTitle(listing.getTitle());
            dto.setDescription(listing.getDescription());
            dto.setYear(listing.getYear());
            dto.setMileage(listing.getMileage());
            dto.setFuelType(listing.getFuelType());
            dto.setTransmission(listing.getTransmission());
            dto.setBodyType(listing.getBodyType());
            dto.setColour(listing.getColour());
            dto.setDoors(listing.getDoors());
            dto.setSeats(listing.getSeats());
            dto.setPreviousOwners(listing.getPreviousOwners());
            dto.setCity(listing.getCity());
            dto.setPostcode(listing.getPostcode());
            if (listing.getMake() != null) {
                dto.setMakeName(listing.getMake().getName());
            }
            if (listing.getModel() != null) {
                dto.setModelName(listing.getModel().getName());
            }
            var images = listing.getImageUrls() == null
                    ? List.<String>of()
                    : List.copyOf(listing.getImageUrls());
            dto.setImageUrls(images);
            if (!images.isEmpty()) {
                dto.setImageUrl(images.getFirst());
            }
        }
        if (auction.getSeller() != null) {
            dto.setSellerId(auction.getSeller().getId());
            dto.setSellerName(auction.getSeller().getFullName());
        }
        dto.setStatus(auction.getStatus());
        dto.setStartingBid(auction.getStartingBid());
        dto.setReservePrice(auction.getReservePrice());
        dto.setCurrentHighestBid(auction.getCurrentHighestBid());
        dto.setBidIncrement(auction.getBidIncrement());
        dto.setMinimumNextBid(auction.minimumNextBid());
        dto.setHighestBidderId(auction.getHighestBidderId());
        dto.setStartTime(auction.getStartTime());
        dto.setEndTime(auction.getEndTime());
        dto.setBidCount(auction.getBidCount());
        dto.setReserveMet(auction.isReserveMet());
        dto.setRequestedStartTime(auction.getRequestedStartTime());
        dto.setRequestedEndTime(auction.getRequestedEndTime());
        dto.setReviewedAt(auction.getReviewedAt());
        dto.setReviewNotes(auction.getReviewNotes());
        if (auction.getReviewedBy() != null) {
            dto.setReviewedById(auction.getReviewedBy().getId());
            dto.setReviewedByName(auction.getReviewedBy().getFullName());
        }
        return dto;
    }

    public BidDto toDto(Bid bid) {
        if (bid == null) {
            return null;
        }
        BidDto dto = new BidDto();
        dto.setId(bid.getId());
        dto.setAuctionId(bid.getAuction().getId());
        dto.setBidderId(bid.getBidder().getId());
        dto.setBidderName(bid.getBidder().getFullName());
        dto.setAmount(bid.getAmount());
        dto.setPlacedAt(bid.getPlacedAt());
        dto.setWinning(bid.isWinning());
        return dto;
    }

    public CartDto toDto(Cart cart) {
        CartDto dto = new CartDto();
        dto.setId(cart.getId());
        dto.setBuyerId(cart.getBuyer().getId());
        dto.setItemCount(cart.itemCount());
        dto.setSubtotal(cart.subtotal());
        dto.setUpdatedAt(cart.getUpdatedAt());
        dto.setItems(cart.getItems().stream().map(this::toDto).collect(Collectors.toList()));
        return dto;
    }

    public CartDto.CartItemDto toDto(CartItem item) {
        CartDto.CartItemDto dto = new CartDto.CartItemDto();
        dto.setId(item.getId());
        dto.setListingId(item.getListing().getId());
        dto.setTitle(item.getListing().getTitle());
        if (!item.getListing().getImageUrls().isEmpty()) {
            dto.setImageUrl(item.getListing().getImageUrls().getFirst());
        }
        dto.setQuantity(item.getQuantity());
        dto.setUnitPrice(item.getUnitPrice());
        dto.setLineTotal(item.lineTotal());
        return dto;
    }

    public OrderDto toDto(Order order) {
        OrderDto dto = new OrderDto();
        dto.setId(order.getId());
        dto.setBuyerId(order.getBuyer().getId());
        dto.setBuyerEmail(order.getBuyer().getEmail());
        dto.setStatus(order.getStatus());
        dto.setSubtotal(order.getSubtotal());
        dto.setCommissionAmount(order.getCommissionAmount());
        dto.setPlatformFee(order.getPlatformFee());
        dto.setTaxAmount(order.getTaxAmount());
        dto.setTotalAmount(order.getTotalAmount());
        dto.setServiceCharge(order.getServiceCharge());
        dto.setDepositAmount(order.getDepositAmount());
        dto.setRemainderAmount(order.getRemainderAmount());
        dto.setAmountDueNow(order.getAmountDueNow());
        dto.setStripePaymentIntentId(order.getStripePaymentIntentId());
        dto.setReceiptNumber(order.getReceiptNumber());
        dto.setShippingLine1(order.getShippingLine1());
        dto.setShippingLine2(order.getShippingLine2());
        dto.setShippingCity(order.getShippingCity());
        dto.setShippingRegion(order.getShippingRegion());
        dto.setShippingPostcode(order.getShippingPostcode());
        dto.setShippingCountry(order.getShippingCountry());
        dto.setCreatedAt(order.getCreatedAt());
        dto.setPaidAt(order.getPaidAt());
        dto.setDepositPaidAt(order.getDepositPaidAt());
        dto.setRemainderPaidAt(order.getRemainderPaidAt());
        dto.setHandoverNotifiedAt(order.getHandoverNotifiedAt());
        dto.setItems(order.getItems().stream().map(this::toDto).collect(Collectors.toList()));
        return dto;
    }

    public OrderDto.OrderItemDto toDto(OrderItem item) {
        OrderDto.OrderItemDto dto = new OrderDto.OrderItemDto();
        dto.setId(item.getId());
        dto.setListingId(item.getListing().getId());
        dto.setTitleSnapshot(item.getTitleSnapshot());
        dto.setQuantity(item.getQuantity());
        dto.setUnitPrice(item.getUnitPrice());
        dto.setLineTotal(item.getLineTotal());
        return dto;
    }

    public ReceiptDto toReceipt(Order order) {
        ReceiptDto dto = new ReceiptDto();
        dto.setReceiptNumber(order.getReceiptNumber());
        dto.setOrderId(order.getId());
        dto.setBuyerName(order.getBuyer().getFullName());
        dto.setBuyerEmail(order.getBuyer().getEmail());
        dto.setPaidAt(order.getPaidAt());
        dto.setSubtotal(order.getSubtotal());
        dto.setPlatformFee(order.getPlatformFee());
        dto.setTaxAmount(order.getTaxAmount());
        dto.setTotalAmount(order.getTotalAmount());
        dto.setCurrency("GBP");
        dto.setLineItems(order.getItems().stream()
                .map(i -> new ReceiptDto.LineItem(i.getTitleSnapshot(), i.getQuantity(),
                        i.getUnitPrice(), i.getLineTotal()))
                .collect(Collectors.toList()));
        StringBuilder addr = new StringBuilder();
        if (order.getShippingLine1() != null) {
            addr.append(order.getShippingLine1());
        }
        if (order.getShippingLine2() != null && !order.getShippingLine2().isBlank()) {
            addr.append(", ").append(order.getShippingLine2());
        }
        if (order.getShippingCity() != null) {
            addr.append(", ").append(order.getShippingCity());
        }
        if (order.getShippingPostcode() != null) {
            addr.append(", ").append(order.getShippingPostcode());
        }
        dto.setShippingAddress(addr.toString());
        return dto;
    }
}
