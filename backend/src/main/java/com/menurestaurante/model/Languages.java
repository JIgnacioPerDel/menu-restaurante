package com.menurestaurante.model;

import java.util.List;
import java.util.Locale;

/** Idiomas de la carta. El español es el idioma base; los demás se guardan como traducciones. */
public final class Languages {

    public static final String BASE = "es";

    /** Idiomas para los que hay textos de la interfaz en el frontend. */
    public static final List<String> SUPPORTED = List.of("es", "en", "fr", "de");

    private Languages() {
    }

    /** Devuelve el idioma pedido si está soportado (acepta "en-GB", "EN"…) o el idioma base. */
    public static String resolve(String requested) {
        if (requested == null || requested.isBlank()) {
            return BASE;
        }
        String language = requested.trim().toLowerCase(Locale.ROOT);
        int separator = language.indexOf('-');
        if (separator > 0) {
            language = language.substring(0, separator);
        }
        return SUPPORTED.contains(language) ? language : BASE;
    }

    /** Idiomas en los que se puede guardar una traducción (todos menos el base). */
    public static boolean isTranslation(String language) {
        return language != null && !BASE.equals(language) && SUPPORTED.contains(language);
    }
}
