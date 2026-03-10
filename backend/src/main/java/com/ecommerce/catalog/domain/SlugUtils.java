package com.ecommerce.catalog.domain;

import java.text.Normalizer;

/** Utilitário de geração de slug — zero dependências de framework. */
public final class SlugUtils {

    private SlugUtils() {}

    public static String generate(String text) {
        String normalized = Normalizer.normalize(text, Normalizer.Form.NFD)
            .replaceAll("\\p{InCombiningDiacriticalMarks}+", "");

        return normalized
            .toLowerCase()
            .replaceAll("[^a-z0-9\\s-]", "")
            .replaceAll("\\s+", "-")
            .replaceAll("-+", "-")
            .replaceAll("^-|-$", "");
    }
}
