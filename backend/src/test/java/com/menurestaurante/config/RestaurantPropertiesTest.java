package com.menurestaurante.config;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class RestaurantPropertiesTest {

    @Test
    void appliesDefaultsWhenNothingIsConfigured() {
        AppProperties.Restaurant restaurant = new AppProperties.Restaurant(null, " ", false, null);

        assertThat(restaurant.name()).isEqualTo("Menú Restaurante");
        assertThat(restaurant.theme()).isEqualTo("default");
        assertThat(restaurant.languages()).containsExactly("es");
    }

    @Test
    void keepsSupportedLanguagesInFixedOrderWithSpanishFirst() {
        AppProperties.Restaurant restaurant =
                new AppProperties.Restaurant("La Tea", "la-tea", true, List.of("de", "it", "EN"));

        assertThat(restaurant.languages()).containsExactly("es", "en", "de");
    }
}
