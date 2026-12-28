package com.maksim.urlshortener.service;

import com.maksim.urlshortener.dto.UrlStatsResponse;
import com.maksim.urlshortener.entity.Role;
import com.maksim.urlshortener.entity.UrlEntity;
import com.maksim.urlshortener.entity.UserEntity;
import com.maksim.urlshortener.exception.UrlNotFoundException;
import com.maksim.urlshortener.repository.ClickStatsRepository;
import com.maksim.urlshortener.repository.UrlRepository;
import com.maksim.urlshortener.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AnalyticsService {

    private final ClickStatsRepository clickStatsRepository;
    private final UrlRepository urlRepository;
    private final UserRepository userRepository;

    public AnalyticsService(ClickStatsRepository clickStatsRepository,
                            UrlRepository urlRepository,
                            UserRepository userRepository) {
        this.clickStatsRepository = clickStatsRepository;
        this.urlRepository = urlRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public UrlStatsResponse getStatsForCurrentUser(String shortCode) {
        UrlEntity url = urlRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new UrlNotFoundException(shortCode));

        UserEntity currentUser = getCurrentUser()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Не авторизован"));

        boolean isOwner = url.getOwner() != null
                && url.getOwner().getId().equals(currentUser.getId());
        boolean isAdmin = currentUser.getRole() == Role.ADMIN;

        if (!isOwner && !isAdmin) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Нет доступа к статистике этой ссылки");
        }

        return clickStatsRepository.findById(shortCode)
                .map(stats -> new UrlStatsResponse(shortCode, stats.getClickCount(), stats.getLastClickedAt()))
                .orElseGet(() -> new UrlStatsResponse(shortCode, 0, null));
    }

    private java.util.Optional<UserEntity> getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getPrincipal())) {
            return java.util.Optional.empty();
        }
        return userRepository.findByUsername(authentication.getName());
    }
}
