package com.maksim.urlshortener.analytics;

import java.time.Instant;

public class LinkClickedEvent {

    private String shortCode;
    private Instant clickedAt;

    public LinkClickedEvent() {
    }

    public LinkClickedEvent(String shortCode, Instant clickedAt) {
        this.shortCode = shortCode;
        this.clickedAt = clickedAt;
    }

    public String getShortCode() {
        return shortCode;
    }

    public void setShortCode(String shortCode) {
        this.shortCode = shortCode;
    }

    public Instant getClickedAt() {
        return clickedAt;
    }

    public void setClickedAt(Instant clickedAt) {
        this.clickedAt = clickedAt;
    }
}
