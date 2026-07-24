package com.autodeals.infrastructure.auction;

import com.autodeals.application.command.PlaceBidCommand;
import com.autodeals.application.dto.AuctionDto;
import com.autodeals.application.dto.BidDto;
import com.autodeals.application.exception.BidRejectedException;
import com.autodeals.application.exception.DomainException;
import com.autodeals.application.exception.NotFoundException;
import com.autodeals.application.exception.UnauthorizedException;
import com.autodeals.application.port.AuctionRepository;
import com.autodeals.application.port.BidRepository;
import com.autodeals.application.port.UserRepository;
import com.autodeals.application.port.VehicleListingRepository;
import com.autodeals.application.service.AuctionService;
import com.autodeals.domain.entity.Auction;
import com.autodeals.domain.entity.Bid;
import com.autodeals.domain.entity.User;
import com.autodeals.domain.entity.VehicleListing;
import com.autodeals.domain.enums.AuctionStatus;
import com.autodeals.domain.enums.Role;
import com.autodeals.domain.event.BidPlacedEvent;
import com.autodeals.infrastructure.mapper.DtoMapper;
import com.autodeals.infrastructure.pubsub.AuctionEventPublisher;
import com.autodeals.infrastructure.websocket.AuctionWebSocketHandler;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuctionServiceImpl implements AuctionService {

    private final AuctionRepository auctionRepository;
    private final BidRepository bidRepository;
    private final UserRepository userRepository;
    private final VehicleListingRepository listingRepository;
    private final AuctionCache auctionCache;
    private final AuctionWebSocketHandler webSocketHandler;
    private final AuctionEventPublisher eventPublisher;
    private final DtoMapper mapper;

    public AuctionServiceImpl(AuctionRepository auctionRepository,
                              BidRepository bidRepository,
                              UserRepository userRepository,
                              VehicleListingRepository listingRepository,
                              AuctionCache auctionCache,
                              AuctionWebSocketHandler webSocketHandler,
                              AuctionEventPublisher eventPublisher,
                              DtoMapper mapper) {
        this.auctionRepository = auctionRepository;
        this.bidRepository = bidRepository;
        this.userRepository = userRepository;
        this.listingRepository = listingRepository;
        this.auctionCache = auctionCache;
        this.webSocketHandler = webSocketHandler;
        this.eventPublisher = eventPublisher;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public AuctionDto createAuction(UUID listingId, UUID sellerId, BigDecimal startingBid,
                                    BigDecimal reservePrice, BigDecimal bidIncrement,
                                    Instant startTime, Instant endTime) {
        VehicleListing listing = listingRepository.findById(listingId)
                .orElseThrow(() -> new NotFoundException("VehicleListing", listingId));
        User seller = userRepository.findById(sellerId)
                .orElseThrow(() -> new NotFoundException("User", sellerId));
        if (!listing.isOwnedBy(sellerId)) {
            throw new UnauthorizedException("Only the listing seller can create an auction");
        }
        if (!startTime.isAfter(Instant.now())) {
            throw new DomainException("Go-live start must be in the future so a reviewer can approve it");
        }

        Auction auction = new Auction(listing, seller, startingBid, reservePrice, bidIncrement, startTime, endTime);
        // Always pending review — reviewer must approve before SCHEDULED/LIVE
        auction.submitForReview();
        return mapper.toDto(auctionRepository.save(auction));
    }

    @Override
    @Transactional(readOnly = true)
    public AuctionDto getById(UUID auctionId) {
        return mapper.toDto(auctionRepository.findById(auctionId)
                .orElseThrow(() -> new NotFoundException("Auction", auctionId)));
    }

    @Override
    @Transactional(readOnly = true)
    public AuctionDto getByListingId(UUID listingId) {
        return mapper.toDto(auctionRepository.findByListingId(listingId)
                .orElseThrow(() -> new NotFoundException("Auction for listing", listingId)));
    }

    @Override
    @Transactional(readOnly = true)
    public List<AuctionDto> findLiveAuctions() {
        return auctionRepository.findLiveAuctions().stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<AuctionDto> findUpcomingAuctions() {
        return auctionRepository.findUpcomingAuctions().stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<AuctionDto> findPendingReview() {
        return auctionRepository.findPendingReview().stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public AuctionDto approveAuction(UUID auctionId, UUID reviewerId,
                                     Instant confirmedStart, Instant confirmedEnd, String notes) {
        Auction auction = auctionRepository.findById(auctionId)
                .orElseThrow(() -> new NotFoundException("Auction", auctionId));
        User reviewer = requireReviewer(reviewerId);
        try {
            auction.approve(reviewer, confirmedStart, confirmedEnd, notes);
        } catch (IllegalArgumentException | IllegalStateException e) {
            throw new DomainException(e.getMessage());
        }
        Auction saved = auctionRepository.save(auction);
        auctionCache.putHighestBid(saved.getId(), saved.getStartingBid(), null, 0, saved.getEndTime());
        return mapper.toDto(saved);
    }

    @Override
    @Transactional
    public AuctionDto rejectAuction(UUID auctionId, UUID reviewerId, String reason) {
        Auction auction = auctionRepository.findById(auctionId)
                .orElseThrow(() -> new NotFoundException("Auction", auctionId));
        User reviewer = requireReviewer(reviewerId);
        try {
            auction.reject(reviewer, reason);
        } catch (IllegalArgumentException | IllegalStateException e) {
            throw new DomainException(e.getMessage());
        }
        return mapper.toDto(auctionRepository.save(auction));
    }

    @Override
    @Transactional
    public BidDto placeBid(PlaceBidCommand command) {
        Auction auction = auctionRepository.findById(command.auctionId())
                .orElseThrow(() -> new NotFoundException("Auction", command.auctionId()));

        auctionCache.get(command.auctionId()).ifPresent(cached -> {
            if (cached.endTime() != null && !Instant.now().isBefore(cached.endTime())) {
                throw new BidRejectedException("Auction has ended");
            }
            if (cached.highestBid() != null
                    && command.amount().compareTo(cached.highestBid().add(auction.getBidIncrement())) < 0) {
                throw new BidRejectedException(
                        "Bid must be at least " + cached.highestBid().add(auction.getBidIncrement()));
            }
        });

        User bidder = userRepository.findById(command.bidderId())
                .orElseThrow(() -> new NotFoundException("User", command.bidderId()));

        Bid bid;
        try {
            bid = auction.placeBid(bidder, command.amount());
        } catch (IllegalArgumentException | IllegalStateException e) {
            throw new BidRejectedException(e.getMessage());
        }

        Auction savedAuction = auctionRepository.save(auction);
        Bid savedBid = bidRepository.save(bid);

        auctionCache.putHighestBid(
                savedAuction.getId(),
                savedBid.getAmount(),
                bidder.getId(),
                savedAuction.getBidCount(),
                savedAuction.getEndTime()
        );

        BidDto dto = mapper.toDto(savedBid);
        webSocketHandler.broadcastBid(savedAuction.getId(), dto);
        eventPublisher.publishBidPlaced(new BidPlacedEvent(
                savedAuction.getId(), savedBid.getId(), bidder.getId(), savedBid.getAmount()));

        return dto;
    }

    @Override
    @Transactional(readOnly = true)
    public List<BidDto> getBids(UUID auctionId) {
        if (auctionRepository.findById(auctionId).isEmpty()) {
            throw new NotFoundException("Auction", auctionId);
        }
        return bidRepository.findByAuctionId(auctionId).stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<BidDto> findBidsByBidder(UUID bidderId) {
        return bidRepository.findByBidderId(bidderId).stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public AuctionDto cancelAuction(UUID auctionId, UUID requesterId) {
        Auction auction = auctionRepository.findById(auctionId)
                .orElseThrow(() -> new NotFoundException("Auction", auctionId));
        if (!auction.getSeller().getId().equals(requesterId)) {
            throw new UnauthorizedException("Only the seller can cancel the auction");
        }
        auction.cancel();
        auctionCache.evict(auctionId);
        return mapper.toDto(auctionRepository.save(auction));
    }

    @Override
    @Transactional
    public AuctionDto requeueToUpcoming(UUID auctionId, UUID adminId, Instant newStart, Instant newEnd) {
        User admin = userRepository.findById(adminId)
                .orElseThrow(() -> new NotFoundException("User", adminId));
        if (!admin.getRoles().contains(Role.ADMIN)) {
            throw new UnauthorizedException("Only admins can requeue completed auctions");
        }
        Auction auction = auctionRepository.findById(auctionId)
                .orElseThrow(() -> new NotFoundException("Auction", auctionId));
        try {
            auction.requeueToUpcoming(newStart, newEnd);
        } catch (IllegalStateException | IllegalArgumentException e) {
            throw new DomainException(e.getMessage());
        }
        auctionCache.evict(auctionId);
        return mapper.toDto(auctionRepository.save(auction));
    }

    @Override
    @Transactional(readOnly = true)
    public List<AuctionDto> findCompletedAuctions() {
        return auctionRepository.findCompletedAuctions().stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void processEndedAuctions() {
        Instant now = Instant.now();
        for (Auction auction : auctionRepository.findEndingBefore(now)) {
            if (auction.getStatus() == AuctionStatus.LIVE) {
                auction.end();
                auctionRepository.save(auction);
                auctionCache.evict(auction.getId());
            }
        }
    }

    @Override
    @Transactional
    public void processScheduledGoLive() {
        Instant now = Instant.now();
        for (Auction auction : auctionRepository.findReadyToGoLive(now)) {
            try {
                auction.goLive();
                Auction saved = auctionRepository.save(auction);
                auctionCache.putHighestBid(
                        saved.getId(),
                        saved.getCurrentHighestBid() != null ? saved.getCurrentHighestBid() : saved.getStartingBid(),
                        saved.getHighestBidderId(),
                        saved.getBidCount(),
                        saved.getEndTime()
                );
            } catch (IllegalStateException ignored) {
                // race / already transitioned
            }
        }
    }

    private User requireReviewer(UUID reviewerId) {
        User reviewer = userRepository.findById(reviewerId)
                .orElseThrow(() -> new NotFoundException("User", reviewerId));
        if (!reviewer.getRoles().contains(Role.REVIEWER) && !reviewer.getRoles().contains(Role.ADMIN)) {
            throw new UnauthorizedException("Only reviewers can approve or reject auctions");
        }
        return reviewer;
    }
}
