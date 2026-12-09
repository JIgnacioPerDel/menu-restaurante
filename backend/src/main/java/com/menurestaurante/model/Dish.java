package com.menurestaurante.model;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapKeyColumn;
import jakarta.persistence.Table;
import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@Entity
@Table(name = "dishes")
public class Dish extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id")
    private Category category;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(length = 500)
    private String description;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Column(nullable = false)
    private boolean available = true;

    /** Orden dentro de la categoría (menor = antes). A igual posición, por nombre. */
    @Column(nullable = false)
    private int position;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "dish_allergens", joinColumns = @JoinColumn(name = "dish_id"))
    @Column(name = "allergen", length = 30)
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    private Set<Allergen> allergens = EnumSet.noneOf(Allergen.class);

    /** Traducciones por idioma ("en", "fr", "de"). El español está en name y description. */
    @ElementCollection
    @CollectionTable(name = "dish_translations", joinColumns = @JoinColumn(name = "dish_id"))
    @MapKeyColumn(name = "locale", length = 5)
    @BatchSize(size = 50)
    private Map<String, DishTranslation> translations = new HashMap<>();

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public int getPosition() {
        return position;
    }

    public void setPosition(int position) {
        this.position = position;
    }

    public Set<Allergen> getAllergens() {
        return allergens;
    }

    public void setAllergens(Set<Allergen> allergens) {
        this.allergens.clear();
        this.allergens.addAll(allergens);
    }

    public Map<String, DishTranslation> getTranslations() {
        return translations;
    }

    public void setTranslations(Map<String, DishTranslation> translations) {
        this.translations.clear();
        this.translations.putAll(translations);
    }

    /** Nombre en el idioma pedido, o en español si no hay traducción. */
    public String getName(String language) {
        DishTranslation translation = translations.get(language);
        return translation != null && hasText(translation.getName()) ? translation.getName() : name;
    }

    /** Descripción en el idioma pedido, o en español si no hay traducción. */
    public String getDescription(String language) {
        DishTranslation translation = translations.get(language);
        return translation != null && hasText(translation.getDescription()) ? translation.getDescription() : description;
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
