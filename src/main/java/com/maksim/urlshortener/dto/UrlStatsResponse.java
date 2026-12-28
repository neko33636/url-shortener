package com.maksim.urlshortener.dto;

import java.time.Instant;

public class UrlStatsResponse {

    private String shortCode;
    private long clickCount;
    private Instant lastClickedAt;

    public UrlStatsResponse() {
    }

    public UrlStatsResponse(String shortCode, long clickCount, Instant lastClickedAt) {
        this.shortCode = shortCode;
        this.clickCount = clickCount;
        this.lastClickedAt = lastClickedAt;
    }

    public String getShortCode() {
        return shortCode;
    }

    public void setShortCode(String shortCode) {
        this.shortCode = shortCode;
    }

    public long getClickCount() {
        return clickCount;
    }

    public void setClickCount(long clickCount) {
        this.clickCount = clickCount;
    }

    public Instant getLastClickedAt() {
        return lastClickedAt;
    }

    public void setLastClickedAt(Instant lastClickedAt) {
        this.lastClickedAt = lastClickedAt;
    }
}
