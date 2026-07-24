package com.autodeals.application.port;

import com.autodeals.domain.entity.Bid;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BidRepository {

    Bid save(Bid bid);

    Optional<Bid> findById(UUID id);

    List<Bid> findByAuctionId(UUID auctionId);

    List<Bid> findByBidderId(UUID bidderId);

    Optional<Bid> findWinningBid(UUID auctionId);

    long countByAuctionId(UUID auctionId);
}
