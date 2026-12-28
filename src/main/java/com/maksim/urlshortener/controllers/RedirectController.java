package com.maksim.urlshortener.controllers;

import com.maksim.urlshortener.analytics.ClickEventPublisher;
import com.maksim.urlshortener.service.UrlService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class RedirectController {

    private final UrlService urlService;
    private final ClickEventPublisher clickEventPublisher;

    public RedirectController(UrlService urlService, ClickEventPublisher clickEventPublisher) {
        this.urlService = urlService;
        this.clickEventPublisher = clickEventPublisher;
    }

    @GetMapping("/r/{shortCode}")
    public ResponseEntity<Void> redirect(@PathVariable String shortCode) {
        String originalUrl = urlService.getOriginalUrl(shortCode);
        clickEventPublisher.publishClick(shortCode);

        return ResponseEntity
                .status(302)
                .header("Location", originalUrl)
                .build();
    }
}
