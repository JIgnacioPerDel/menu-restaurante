package com.menurestaurante.model;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class LanguagesTest {

    @Test
    void resolvesSupportedLanguagesAndRegionVariants() {
        assertThat(Languages.resolve("en")).isEqualTo("en");
        assertThat(Languages.resolve("DE")).isEqualTo("de");
        assertThat(Languages.resolve("fr-FR")).isEqualTo("fr");
    }

    @Test
    void fallsBackToSpanish() {
        assertThat(Languages.resolve(null)).isEqualTo("es");
        assertThat(Languages.resolve(" ")).isEqualTo("es");
        assertThat(Languages.resolve("it")).isEqualTo("es");
    }

    @Test
    void onlyNonBaseSupportedLanguagesAreTranslations() {
        assertThat(Languages.isTranslation("en")).isTrue();
        assertThat(Languages.isTranslation("es")).isFalse();
        assertThat(Languages.isTranslation("it")).isFalse();
        assertThat(Languages.isTranslation(null)).isFalse();
    }
}
