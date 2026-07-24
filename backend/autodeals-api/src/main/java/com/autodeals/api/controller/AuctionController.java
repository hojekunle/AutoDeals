package com.autodeals.api.controller;

import com.autodeals.application.command.PlaceBidCommand;
import com.autodeals.application.dto.AuctionDto;
import com.autodeals.application.dto.BidDto;
import com.autodeals.application.service.AuctionService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auctions")
public class AuctionController {

    private final AuctionService auctionService;

    public AuctionController(AuctionService auctionService) {
        this.auctionService = auctionService;
    }

    @GetMapping
    public ResponseEntity<List<AuctionDto>> live() {
        return ResponseEntity.ok(auctionService.findLiveAuctions());
    }

    @GetMapping("/live")
    public ResponseEntity<List<AuctionDto>> liveExplicit() {
        return ResponseEntity.ok(auctionService.findLiveAuctions());
    }

    @GetMapping("/upcoming")
    public ResponseEntity<List<AuctionDto>> upcoming() {
        return ResponseEntity.ok(auctionService.findUpcomingAuctions());
    }

    @GetMapping("/pending-review")
    @PreAuthorize("hasAnyRole('REVIEWER','ADMIN')")
    public ResponseEntity<List<AuctionDto>> pendingReview() {
        return ResponseEntity.ok(auctionService.findPendingReview());
    }

    @GetMapping("/completed")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<AuctionDto>> completed() {
        return ResponseEntity.ok(auctionService.findCompletedAuctions());
    }

    @GetMapping("/me/bids")
    public ResponseEntity<List<BidDto>> myBids(Authentication auth) {
        return ResponseEntity.ok(auctionService.findBidsByBidder(UUID.fromString(auth.getName())));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AuctionDto> get(@PathVariable UUID id) {
        return ResponseEntity.ok(auctionService.getById(id));
    }

    @GetMapping("/listing/{listingId}")
    public ResponseEntity<AuctionDto> byListing(@PathVariable UUID listingId) {
        return ResponseEntity.ok(auctionService.getByListingId(listingId));
    }

    @GetMapping("/{id}/bids")
    public ResponseEntity<List<BidDto>> bids(@PathVariable UUID id) {
        return ResponseEntity.ok(auctionService.getBids(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('DEALER','PRIVATE_SELLER','ADMIN')")
    public ResponseEntity<AuctionDto> create(@Valid @RequestBody CreateAuctionRequest request,
                                             Authentication auth) {
        UUID sellerId = UUID.fromString(auth.getName());
        AuctionDto dto = auctionService.createAuction(
                request.listingId(), sellerId, request.startingBid(),
                request.reservePrice(), request.bidIncrement(),
                request.startTime(), request.endTime());
        return ResponseEntity.status(HttpStatus.CREATED).body(dto);
    }

    @PostMapping("/{id}/approve")
    @PreAuthorize("hasAnyRole('REVIEWER','ADMIN')")
    public ResponseEntity<AuctionDto> approve(@PathVariable UUID id,
                                              @RequestBody(required = false) ReviewDecisionRequest request,
                                              Authentication auth) {
        UUID reviewerId = UUID.fromString(auth.getName());
        ReviewDecisionRequest body = request != null ? request : new ReviewDecisionRequest(null, null, null);
        return ResponseEntity.ok(auctionService.approveAuction(
                id, reviewerId, body.confirmedStartTime(), body.confirmedEndTime(), body.notes()));
    }

    @PostMapping("/{id}/reject")
    @PreAuthorize("hasAnyRole('REVIEWER','ADMIN')")
    public ResponseEntity<AuctionDto> reject(@PathVariable UUID id,
                                             @Valid @RequestBody RejectRequest request,
                                             Authentication auth) {
        UUID reviewerId = UUID.fromString(auth.getName());
        return ResponseEntity.ok(auctionService.rejectAuction(id, reviewerId, request.reason()));
    }

    @PostMapping("/{id}/requeue")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AuctionDto> requeue(@PathVariable UUID id,
                                              @Valid @RequestBody RequeueRequest request,
                                              Authentication auth) {
        return ResponseEntity.ok(auctionService.requeueToUpcoming(
                id, UUID.fromString(auth.getName()), request.newStartTime(), request.newEndTime()));
    }

    @PostMapping("/{id}/bids")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<BidDto> placeBid(@PathVariable UUID id,
                                           @Valid @RequestBody PlaceBidRequest request,
                                           Authentication auth) {
        UUID bidderId = UUID.fromString(auth.getName());
        BidDto bid = auctionService.placeBid(new PlaceBidCommand(id, bidderId, request.amount()));
        return ResponseEntity.status(HttpStatus.CREATED).body(bid);
    }

    @PostMapping("/{id}/cancel")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<AuctionDto> cancel(@PathVariable UUID id, Authentication auth) {
        return ResponseEntity.ok(auctionService.cancelAuction(id, UUID.fromString(auth.getName())));
    }

    public record CreateAuctionRequest(
            @NotNull UUID listingId,
            @NotNull BigDecimal startingBid,
            BigDecimal reservePrice,
            @NotNull BigDecimal bidIncrement,
            @NotNull Instant startTime,
            @NotNull Instant endTime
    ) {
    }

    public record PlaceBidRequest(@NotNull BigDecimal amount) {
    }

    public record ReviewDecisionRequest(Instant confirmedStartTime, Instant confirmedEndTime, String notes) {
    }

    public record RejectRequest(@NotBlank String reason) {
    }

    public record RequeueRequest(@NotNull Instant newStartTime, @NotNull Instant newEndTime) {
    }
}
