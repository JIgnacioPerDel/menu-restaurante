package com.menurestaurante.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.menurestaurante.model.Allergen;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * @param translations solo en el panel; la carta pública ya devuelve name y description en el idioma pedido
 */
public record DishResponse(
        Long id,
        Long categoryId,
        String name,
        String description,
        BigDecimal price,
        boolean available,
        List<Allergen> allergens,
        int position,
        @JsonInclude(JsonInclude.Include.NON_NULL) Map<String, DishTranslationDto> translations
) {
}
