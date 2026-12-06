package com.menurestaurante.dto;

import java.util.List;

/**
 * Ajustes públicos del restaurante que necesita el frontend para pintarse.
 *
 * @param theme     tema visual ("default" o "la-tea")
 * @param demo      si es true, se muestra el aviso de proyecto de demostración
 * @param languages idiomas que se ofrecen al cliente; el primero es el base
 */
public record SettingsResponse(String name, String theme, boolean demo, List<String> languages) {
}
