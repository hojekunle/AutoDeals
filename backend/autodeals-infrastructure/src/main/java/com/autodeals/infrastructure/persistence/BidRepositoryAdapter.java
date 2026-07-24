package com.autodeals.infrastructure.persistence;

import com.autodeals.application.port.BidRepository;
import com.autodeals.domain.entity.Bid;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class BidRepositoryAdapter implements BidRepository {

    private final JpaBidRepository jpa;

    public BidRepositoryAdapter(JpaBidRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Bid save(Bid bid) {
        return jpa.save(bid);
    }

    @Override
    public Optional<Bid> findById(UUID id) {
        return jpa.findById(id);
    }

    @Override
    public List<Bid> findByAuctionId(UUID auctionId) {
        return jpa.findByAuctionIdOrderByPlacedAtDesc(auctionId);
    }

    @Override
    public List<Bid> findByBidderId(UUID bidderId) {
        return jpa.findByBidderId(bidderId);
    }

    @Override
    public Optional<Bid> findWinningBid(UUID auctionId) {
        return jpa.findWinningBid(auctionId);
    }

    @Override
    public long countByAuctionId(UUID auctionId) {
        return jpa.countByAuctionId(auctionId);
    }
}
