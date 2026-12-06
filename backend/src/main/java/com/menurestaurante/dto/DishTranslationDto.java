package com.menurestaurante.dto;

import jakarta.validation.constraints.Size;

/** Nombre y descripción de un plato en otro idioma. Vacíos = se muestra el texto en español. */
public record DishTranslationDto(@Size(max = 100) String name, @Size(max = 500) String description) {
}
