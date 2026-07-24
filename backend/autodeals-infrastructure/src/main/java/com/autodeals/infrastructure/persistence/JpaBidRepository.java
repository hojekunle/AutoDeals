package com.autodeals.infrastructure.persistence;

import com.autodeals.domain.entity.Bid;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface JpaBidRepository extends JpaRepository<Bid, UUID> {

    List<Bid> findByAuctionIdOrderByPlacedAtDesc(UUID auctionId);

    List<Bid> findByBidderId(UUID bidderId);

    @Query("SELECT b FROM Bid b WHERE b.auction.id = :auctionId AND b.isWinning = true")
    Optional<Bid> findWinningBid(@Param("auctionId") UUID auctionId);

    long countByAuctionId(UUID auctionId);
}
