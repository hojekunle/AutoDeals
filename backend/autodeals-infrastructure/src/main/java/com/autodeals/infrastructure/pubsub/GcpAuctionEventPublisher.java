package com.autodeals.infrastructure.pubsub;

import com.autodeals.domain.event.BidPlacedEvent;
import com.autodeals.infrastructure.properties.AutodealsProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.cloud.spring.pubsub.core.PubSubTemplate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(prefix = "autodeals.gcp.pubsub", name = "enabled", havingValue = "true")
public class GcpAuctionEventPublisher implements AuctionEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(GcpAuctionEventPublisher.class);

    private final PubSubTemplate pubSubTemplate;
    private final ObjectMapper objectMapper;
    private final String topic;

    public GcpAuctionEventPublisher(PubSubTemplate pubSubTemplate,
                                    ObjectMapper objectMapper,
                                    AutodealsProperties properties) {
        this.pubSubTemplate = pubSubTemplate;
        this.objectMapper = objectMapper;
        this.topic = properties.getGcp().getPubsub().getTopic();
    }

    @Override
    public void publishBidPlaced(BidPlacedEvent event) {
        try {
            String payload = objectMapper.writeValueAsString(MapOf(event));
            pubSubTemplate.publish(topic, payload);
            log.debug("Published BidPlacedEvent to GCP topic {}", topic);
        } catch (Exception e) {
            log.error("Failed to publish BidPlacedEvent to GCP Pub/Sub", e);
        }
    }

    private static java.util.Map<String, Object> MapOf(BidPlacedEvent event) {
        return java.util.Map.of(
                "eventId", event.eventId().toString(),
                "occurredAt", event.occurredAt().toString(),
                "auctionId", event.auctionId().toString(),
                "bidId", event.bidId().toString(),
                "bidderId", event.bidderId().toString(),
                "amount", event.amount()
        );
    }
}
