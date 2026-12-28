package com.maksim.urlshortener.analytics;

import com.maksim.urlshortener.entity.ClickStatsEntity;
import com.maksim.urlshortener.repository.ClickStatsRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

/**
 * Test double: writes click stats directly without Kafka.
 */
@Component
@Profile("test")
public class DirectClickEventPublisher implements ClickEventPublisher {

    private final ClickStatsRepository clickStatsRepository;

    public DirectClickEventPublisher(ClickStatsRepository clickStatsRepository) {
        this.clickStatsRepository = clickStatsRepository;
    }

    @Override
    @Transactional
    public void publishClick(String shortCode) {
        ClickStatsEntity stats = clickStatsRepository.findById(shortCode)
                .orElseGet(() -> {
                    ClickStatsEntity created = new ClickStatsEntity();
                    created.setShortCode(shortCode);
                    created.setClickCount(0);
                    return created;
                });
        stats.setClickCount(stats.getClickCount() + 1);
        stats.setLastClickedAt(Instant.now());
        clickStatsRepository.save(stats);
    }
}
