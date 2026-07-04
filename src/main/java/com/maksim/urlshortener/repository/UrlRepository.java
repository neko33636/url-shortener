package com.maksim.urlshortener.repository;

import com.maksim.urlshortener.entity.UrlEntity;
import com.maksim.urlshortener.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UrlRepository extends JpaRepository<UrlEntity, Long> {
    Optional<UrlEntity> findByShortCode(String shortCode);

    List<UrlEntity> findAllByOrderByIdDesc();

    List<UrlEntity> findByOwnerOrderByIdDesc(UserEntity owner);
}