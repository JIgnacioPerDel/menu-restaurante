package com.menurestaurante.model;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapKeyColumn;
import jakarta.persistence.Table;
import org.hibernate.annotations.BatchSize;

import java.util.HashMap;
import java.util.Map;

@Entity
@Table(name = "categories")
public class Category extends BaseEntity {

    @Column(nullable = false, unique = true, length = 60)
    private String name;

    @Column(nullable = false)
    private int position;

    /** Nombre en otros idiomas ("en", "fr", "de"). */
    @ElementCollection
    @CollectionTable(name = "category_translations", joinColumns = @JoinColumn(name = "category_id"))
    @MapKeyColumn(name = "locale", length = 5)
    @Column(name = "name", length = 60, nullable = false)
    @BatchSize(size = 50)
    private Map<String, String> translations = new HashMap<>();

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getPosition() {
        return position;
    }

    public void setPosition(int position) {
        this.position = position;
    }

    public Map<String, String> getTranslations() {
        return translations;
    }

    public void setTranslations(Map<String, String> translations) {
        this.translations.clear();
        this.translations.putAll(translations);
    }

    /** Nombre en el idioma pedido, o en español si no hay traducción. */
    public String getName(String language) {
        String translated = translations.get(language);
        return translated != null && !translated.isBlank() ? translated : name;
    }
}
