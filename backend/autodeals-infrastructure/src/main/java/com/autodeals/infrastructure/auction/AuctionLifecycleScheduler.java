package com.autodeals.infrastructure.auction;

import com.autodeals.application.service.AuctionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class AuctionLifecycleScheduler {

    private static final Logger log = LoggerFactory.getLogger(AuctionLifecycleScheduler.class);

    private final AuctionService auctionService;

    public AuctionLifecycleScheduler(AuctionService auctionService) {
        this.auctionService = auctionService;
    }

    @Scheduled(fixedDelayString = "${autodeals.auction.go-live-poll-ms:30000}")
    public void promoteScheduledAuctions() {
        try {
            auctionService.processScheduledGoLive();
            auctionService.processEndedAuctions();
        } catch (Exception e) {
            log.warn("Auction lifecycle tick failed: {}", e.getMessage());
        }
    }
}
