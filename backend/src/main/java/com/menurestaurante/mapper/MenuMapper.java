package com.menurestaurante.mapper;

import com.menurestaurante.dto.CategoryResponse;
import com.menurestaurante.dto.DishResponse;
import com.menurestaurante.dto.DishTranslationDto;
import com.menurestaurante.model.Category;
import com.menurestaurante.model.Dish;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

@Component
public class MenuMapper {

    public CategoryResponse toResponse(Category category) {
        return new CategoryResponse(category.getId(), category.getName(), category.getPosition(),
                new TreeMap<>(category.getTranslations()));
    }

    /** Plato para el panel: textos en español y todas sus traducciones. */
    public DishResponse toResponse(Dish dish) {
        Map<String, DishTranslationDto> translations = dish.getTranslations().entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getKey,
                        e -> new DishTranslationDto(e.getValue().getName(), e.getValue().getDescription()),
                        (a, b) -> a, TreeMap::new));
        return new DishResponse(
                dish.getId(),
                dish.getCategory().getId(),
                dish.getName(),
                dish.getDescription(),
                dish.getPrice(),
                dish.isAvailable(),
                dish.getAllergens().stream().sorted().toList(),
                dish.getPosition(),
                translations
        );
    }

    /** Plato para la carta pública: textos ya en el idioma pedido (o en español si falta la traducción). */
    public DishResponse toPublicResponse(Dish dish, String language) {
        return new DishResponse(
                dish.getId(),
                dish.getCategory().getId(),
                dish.getName(language),
                dish.getDescription(language),
                dish.getPrice(),
                dish.isAvailable(),
                dish.getAllergens().stream().sorted().toList(),
                dish.getPosition(),
                null
        );
    }
}
