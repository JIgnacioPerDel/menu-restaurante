package com.menurestaurante.dto;

import com.menurestaurante.model.Allergen;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Set;

/**
 * @param position     orden dentro de la categoría. Si es null, se conserva (0 en un plato nuevo)
 * @param translations traducciones por idioma ("en", "fr", "de"). Si es null, se conservan las que ya tenía el plato.
 */
public record DishRequest(
        @NotNull Long categoryId,
        @NotBlank @Size(max = 100) String name,
        @Size(max = 500) String description,
        @NotNull @DecimalMin("0.00") @Digits(integer = 8, fraction = 2) BigDecimal price,
        boolean available,
        Set<Allergen> allergens,
        @PositiveOrZero Integer position,
        Map<String, @Valid DishTranslationDto> translations
) {
}
