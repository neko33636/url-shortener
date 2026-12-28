package com.maksim.urlshortener.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class UrlValidatorTest {

    @Test
    void acceptsHttpAndHttpsUrls() {
        assertDoesNotThrow(() -> UrlValidator.validate("https://example.com/path"));
        assertDoesNotThrow(() -> UrlValidator.validate("http://localhost:8080"));
    }

    @Test
    void rejectsBlankUrl() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> UrlValidator.validate("  ")
        );
        assertEquals("URL обязателен", ex.getMessage());
    }

    @Test
    void rejectsUnsupportedScheme() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> UrlValidator.validate("ftp://example.com")
        );
        assertEquals("Допустимы только URL с протоколом http или https", ex.getMessage());
    }

    @Test
    void rejectsUrlWithoutHost() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> UrlValidator.validate("https://")
        );
        assertEquals("Некорректный URL", ex.getMessage());
    }
}
