package com.maksim.urlshortener.controllers;

import com.maksim.urlshortener.dto.CreateUrlRequest;
import com.maksim.urlshortener.dto.CreateUrlResponse;
import com.maksim.urlshortener.dto.UrlListItem;
import com.maksim.urlshortener.dto.UrlStatsResponse;
import com.maksim.urlshortener.service.AnalyticsService;
import com.maksim.urlshortener.service.UrlService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.List;

@RestController
@RequestMapping("/api")
public class UrlController {

    private final UrlService urlService;
    private final AnalyticsService analyticsService;

    public UrlController(UrlService urlService, AnalyticsService analyticsService) {
        this.urlService = urlService;
        this.analyticsService = analyticsService;
    }

    @PostMapping("/urls")
    public CreateUrlResponse create(@RequestBody CreateUrlRequest request, HttpServletRequest httpRequest) {
        String shortCode = urlService.createShortUrl(request.getUrl());
        String baseUrl = resolveBaseUrl(httpRequest);

        CreateUrlResponse response = new CreateUrlResponse();
        response.setShortUrl(baseUrl + "/r/" + shortCode);
        return response;
    }

    @GetMapping("/urls")
    public List<UrlListItem> list(HttpServletRequest httpRequest) {
        return urlService.findUrlsForCurrentUser(resolveBaseUrl(httpRequest));
    }

    @GetMapping("/urls/{shortCode}/stats")
    public UrlStatsResponse stats(@PathVariable String shortCode) {
        return analyticsService.getStatsForCurrentUser(shortCode);
    }

    private String resolveBaseUrl(HttpServletRequest httpRequest) {
        return ServletUriComponentsBuilder.fromRequestUri(httpRequest)
                .replacePath(null)
                .build()
                .toUriString();
    }
}
