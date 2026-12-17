/*
 * Copyright 2008-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble;
import java.util.Locale;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class StringUtilsTest {
    @Test
    public void equalsIgnoreCaseHandlesNullAndEmptyStrings() {
        assertTrue(StringUtils.equalsIgnoreCase(null, null));
        assertFalse(StringUtils.equalsIgnoreCase(null, ""));
        assertFalse(StringUtils.equalsIgnoreCase("", null));
        assertTrue(StringUtils.equalsIgnoreCase("", ""));
        assertTrue(StringUtils.equalsIgnoreCase("HtTpS", "https"));
        assertFalse(StringUtils.equalsIgnoreCase("https", "http"));
    }

    @Test
    public void equalsAnyIgnoreCaseMatchesWholeStringsInArraysAndVarargs() {
        String[] schemes = { "http", "https", "ws" };
        assertTrue(StringUtils.equalsAnyIgnoreCase("HTTP", schemes));
        assertTrue(StringUtils.equalsAnyIgnoreCase("hTTps", "http", "HTTPS", "ws"));
        assertTrue(StringUtils.equalsAnyIgnoreCase("Ws", schemes));
        assertFalse(StringUtils.equalsAnyIgnoreCase("http", "https", "ws"));
        assertFalse(StringUtils.equalsAnyIgnoreCase("http ", schemes));
    }

    @Test
    public void equalsAnyIgnoreCaseDistinguishesMissingCandidatesFromNullElements() {
        assertFalse(StringUtils.equalsAnyIgnoreCase(null, (String[]) null));
        assertFalse(StringUtils.equalsAnyIgnoreCase(null));
        assertFalse(StringUtils.equalsAnyIgnoreCase(null, "", "null"));
        assertTrue(StringUtils.equalsAnyIgnoreCase(null, "x", null));
        assertTrue(StringUtils.equalsAnyIgnoreCase("", null, ""));
        assertFalse(StringUtils.equalsAnyIgnoreCase("", (String) null));
    }

    @Test
    public void equalsIgnoreCaseDoesNotDependOnDefaultLocale() {
        Locale original = Locale.getDefault();
        try {
            Locale.setDefault(Locale.forLanguageTag("tr-TR"));
            assertTrue(StringUtils.equalsIgnoreCase("CONNECTION", "connection"));
            assertTrue(StringUtils.equalsIgnoreCase("DIRECT", "direct"));
            assertTrue(StringUtils.equalsAnyIgnoreCase("DIRECT", "proxy", "direct"));
        } finally {
            Locale.setDefault(original);
        }
    }

    @Test
    public void equalsIgnoreCaseUsesCharacterComparisonWithoutExpandingCase() {
        assertFalse(StringUtils.equalsIgnoreCase("straße", "STRASSE"));
        assertFalse(StringUtils.equalsIgnoreCase("\uFB03", "FFI"));
        assertTrue(StringUtils.equalsIgnoreCase("\u0130", "i"));
        assertTrue(StringUtils.equalsIgnoreCase("\u03C2", "\u03C3"));
        assertTrue(StringUtils.equalsAnyIgnoreCase("\u03C2", "x", "\u03C3"));
        assertFalse(StringUtils.equalsAnyIgnoreCase("straße", "STRASSE", "STRASZE"));
    }
}
