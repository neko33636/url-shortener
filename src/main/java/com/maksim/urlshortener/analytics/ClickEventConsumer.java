package com.maksim.urlshortener.analytics;

import com.maksim.urlshortener.entity.ClickStatsEntity;
import com.maksim.urlshortener.repository.ClickStatsRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Component
@Profile("!test")
public class ClickEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(ClickEventConsumer.class);

    private final ClickStatsRepository clickStatsRepository;

    public ClickEventConsumer(ClickStatsRepository clickStatsRepository) {
        this.clickStatsRepository = clickStatsRepository;
    }

    @KafkaListener(topics = "${app.kafka.clicks-topic}", groupId = "${spring.kafka.consumer.group-id}")
    @Transactional
    public void onClick(LinkClickedEvent event) {
        if (event == null || event.getShortCode() == null || event.getShortCode().isBlank()) {
            return;
        }

        String shortCode = event.getShortCode();
        Instant clickedAt = event.getClickedAt() != null ? event.getClickedAt() : Instant.now();

        ClickStatsEntity stats = clickStatsRepository.findById(shortCode)
                .orElseGet(() -> {
                    ClickStatsEntity created = new ClickStatsEntity();
                    created.setShortCode(shortCode);
                    created.setClickCount(0);
                    return created;
                });

        stats.setClickCount(stats.getClickCount() + 1);
        stats.setLastClickedAt(clickedAt);
        clickStatsRepository.save(stats);

        log.debug("Click recorded for {}: count={}", shortCode, stats.getClickCount());
    }
}
