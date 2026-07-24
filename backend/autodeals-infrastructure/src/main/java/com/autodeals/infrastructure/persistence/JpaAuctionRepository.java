package com.autodeals.infrastructure.persistence;

import com.autodeals.domain.entity.Auction;
import com.autodeals.domain.enums.AuctionStatus;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface JpaAuctionRepository extends JpaRepository<Auction, UUID> {

    Optional<Auction> findByListingId(UUID listingId);

    List<Auction> findByStatus(AuctionStatus status);

    List<Auction> findBySellerId(UUID sellerId);

    @Query("SELECT a FROM Auction a WHERE a.endTime < :cutoff AND a.status = com.autodeals.domain.enums.AuctionStatus.LIVE")
    List<Auction> findEndingBefore(@Param("cutoff") Instant cutoff);

    @Query("SELECT a FROM Auction a WHERE a.status = com.autodeals.domain.enums.AuctionStatus.LIVE")
    List<Auction> findLiveAuctions();

    @Query("""
            SELECT a FROM Auction a
            WHERE a.status = com.autodeals.domain.enums.AuctionStatus.SCHEDULED
            ORDER BY a.startTime ASC
            """)
    List<Auction> findUpcomingAuctions();

    @Query("""
            SELECT a FROM Auction a
            WHERE a.status = com.autodeals.domain.enums.AuctionStatus.PENDING_REVIEW
            ORDER BY a.requestedStartTime ASC
            """)
    List<Auction> findPendingReview();

    @Query("""
            SELECT a FROM Auction a
            WHERE a.status = com.autodeals.domain.enums.AuctionStatus.SCHEDULED
              AND a.startTime <= :now
              AND a.endTime > :now
            """)
    List<Auction> findReadyToGoLive(@Param("now") Instant now);

    @Query("""
            SELECT a FROM Auction a
            WHERE a.status IN (
                com.autodeals.domain.enums.AuctionStatus.ENDED,
                com.autodeals.domain.enums.AuctionStatus.SETTLED,
                com.autodeals.domain.enums.AuctionStatus.CANCELLED
            )
            ORDER BY a.endTime DESC
            """)
    List<Auction> findCompletedAuctions();
}
