package com.maksim.urlshortener.analytics;

public interface ClickEventPublisher {

    void publishClick(String shortCode);
}
