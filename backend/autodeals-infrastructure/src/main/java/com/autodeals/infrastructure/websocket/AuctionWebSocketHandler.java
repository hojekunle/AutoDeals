package com.autodeals.infrastructure.websocket;

import com.autodeals.application.dto.BidDto;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

/**
 * Spring STOMP auction hub (SignalR equivalent).
 * Clients subscribe to /topic/auction/{auctionId}.
 */
@Component
public class AuctionWebSocketHandler {

    private final SimpMessagingTemplate messagingTemplate;

    public AuctionWebSocketHandler(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    public void broadcastBid(java.util.UUID auctionId, BidDto bid) {
        messagingTemplate.convertAndSend("/topic/auction/" + auctionId, bid);
    }

    public void broadcastAuctionUpdate(java.util.UUID auctionId, Object payload) {
        messagingTemplate.convertAndSend("/topic/auction/" + auctionId, payload);
    }
}
