package com.menurestaurante.config;

import com.menurestaurante.model.Languages;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;
import java.util.List;

/**
 * Propiedades propias de la aplicación ({@code app.*} en application.yml).
 *
 * @param publicUrl URL pública del frontend; se usa para construir la URL de los QR
 * @param demoData   si es true, carga una carta y mesas de ejemplo cuando la base de datos está vacía
 * @param restaurant nombre, tema visual e idiomas que ve el cliente
 */
@ConfigurationProperties("app")
public record AppProperties(String publicUrl, boolean demoData, Jwt jwt, Admin admin, Restaurant restaurant) {

    public AppProperties {
        if (restaurant == null) {
            restaurant = new Restaurant(null, null, false, null);
        }
    }

    public record Jwt(String secret, Duration expiration) {
    }

    /** Administrador que se crea al arrancar si todavía no existe. */
    public record Admin(String username, String password) {
    }

    /**
     * Lo que ve el cliente en la carta.
     *
     * @param name      nombre que aparece en la cabecera
     * @param theme     tema visual: "default" (neutro) o "la-tea" (mantel de papel)
     * @param demo      muestra el aviso «Proyecto de demostración»
     * @param languages idiomas que se ofrecen; se ignoran los no soportados y el español va siempre primero
     */
    public record Restaurant(String name, String theme, boolean demo, List<String> languages) {

        public Restaurant {
            name = name == null || name.isBlank() ? "Menú Restaurante" : name.trim();
            theme = theme == null || theme.isBlank() ? "default" : theme.trim();
            List<String> requested = languages == null ? List.of() : languages.stream()
                    .map(Languages::resolve).toList();
            languages = Languages.SUPPORTED.stream()
                    .filter(language -> Languages.BASE.equals(language) || requested.contains(language))
                    .toList();
        }
    }
}
