package com.maksim.urlshortener.analytics;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
@Profile("!test")
public class KafkaClickEventPublisher implements ClickEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(KafkaClickEventPublisher.class);

    private final KafkaTemplate<String, LinkClickedEvent> kafkaTemplate;
    private final String topic;

    public KafkaClickEventPublisher(KafkaTemplate<String, LinkClickedEvent> kafkaTemplate,
                                    @Value("${app.kafka.clicks-topic}") String topic) {
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
    }

    @Override
    public void publishClick(String shortCode) {
        LinkClickedEvent event = new LinkClickedEvent(shortCode, Instant.now());
        try {
            kafkaTemplate.send(topic, shortCode, event);
        } catch (Exception ex) {
            log.warn("Failed to publish click event for {}: {}", shortCode, ex.getMessage());
        }
    }
}
