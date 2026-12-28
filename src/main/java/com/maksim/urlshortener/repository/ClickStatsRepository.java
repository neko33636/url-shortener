package com.maksim.urlshortener.repository;

import com.maksim.urlshortener.entity.ClickStatsEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClickStatsRepository extends JpaRepository<ClickStatsEntity, String> {
}
