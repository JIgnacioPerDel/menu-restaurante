package com.menurestaurante.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.util.Map;

/**
 * @param translations nombre en otros idiomas ("en", "fr", "de"). Si es null, se conservan las que ya tenía.
 */
public record CategoryRequest(
        @NotBlank @Size(max = 60) String name,
        @PositiveOrZero int position,
        Map<String, @Size(max = 60) String> translations
) {
}
