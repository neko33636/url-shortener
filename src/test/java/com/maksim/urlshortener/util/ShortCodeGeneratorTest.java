package com.maksim.urlshortener.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShortCodeGeneratorTest {

    @Test
    void generateReturnsSevenAlphanumericCharacters() {
        String code = ShortCodeGenerator.generate();

        assertEquals(7, code.length());
        assertTrue(code.matches("[A-Za-z0-9]{7}"));
    }
}

