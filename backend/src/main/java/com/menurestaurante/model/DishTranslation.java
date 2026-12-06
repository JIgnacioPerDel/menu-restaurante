package com.menurestaurante.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

/**
 * Nombre y descripción de un plato en otro idioma. Cualquiera de los dos puede ir vacío:
 * entonces se muestra el texto en español (por ejemplo, los nombres de platos típicos no se traducen).
 */
@Embeddable
public class DishTranslation {

    @Column(length = 100)
    private String name;

    @Column(length = 500)
    private String description;

    protected DishTranslation() {
    }

    public DishTranslation(String name, String description) {
        this.name = name;
        this.description = description;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }
}
