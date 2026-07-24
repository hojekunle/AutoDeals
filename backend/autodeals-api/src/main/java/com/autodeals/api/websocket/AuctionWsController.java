package com.autodeals.api.websocket;

import com.autodeals.application.command.PlaceBidCommand;
import com.autodeals.application.dto.BidDto;
import com.autodeals.application.service.AuctionService;
import java.math.BigDecimal;
import java.security.Principal;
import java.util.UUID;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;

@Controller
public class AuctionWsController {

    private final AuctionService auctionService;

    public AuctionWsController(AuctionService auctionService) {
        this.auctionService = auctionService;
    }

    /**
     * STOMP: send to /app/auction/{auctionId}/bid
     * Broadcasts to /topic/auction/{auctionId}
     */
    @MessageMapping("/auction/{auctionId}/bid")
    @SendTo("/topic/auction/{auctionId}")
    public BidDto placeBid(@DestinationVariable UUID auctionId,
                           @Payload PlaceBidWsRequest request,
                           Principal principal) {
        UUID bidderId = request.bidderId() != null
                ? request.bidderId()
                : (principal != null ? UUID.fromString(principal.getName()) : null);
        if (bidderId == null) {
            throw new IllegalArgumentException("bidderId is required");
        }
        return auctionService.placeBid(new PlaceBidCommand(auctionId, bidderId, request.amount()));
    }

    public record PlaceBidWsRequest(UUID bidderId, BigDecimal amount) {
    }
}
