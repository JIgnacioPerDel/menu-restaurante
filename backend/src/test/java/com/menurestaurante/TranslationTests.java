package com.menurestaurante;

import com.menurestaurante.model.Category;
import com.menurestaurante.model.Dish;
import com.menurestaurante.model.DishTranslation;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.util.List;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class TranslationTests extends IntegrationTest {

    private Dish translatedDish() {
        Category category = category("Postres");
        category.setTranslations(Map.of("en", "Desserts", "de", "Nachtisch"));
        Dish dish = dish(category, "Quesillo", "8.00", true);
        dish.setDescription("Flan canario");
        dish.setTranslations(Map.of(
                "en", new DishTranslation(null, "Canarian flan"),
                "de", new DishTranslation("Kanarischer Flan", null)));
        dishRepository.flush();
        return dish;
    }

    @Test
    void publicMenuIsTranslatedWhenLanguageIsRequested() throws Exception {
        translatedDish();

        mockMvc.perform(get("/api/public/menu").param("lang", "en"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Desserts"))
                // Sin nombre traducido se mantiene el nombre en español
                .andExpect(jsonPath("$[0].dishes[0].name").value("Quesillo"))
                .andExpect(jsonPath("$[0].dishes[0].description").value("Canarian flan"))
                // La carta pública no expone el mapa de traducciones
                .andExpect(jsonPath("$[0].dishes[0].translations").doesNotExist());
    }

    @Test
    void missingTranslationsFallBackToSpanish() throws Exception {
        translatedDish();

        mockMvc.perform(get("/api/public/menu").param("lang", "de"))
                .andExpect(jsonPath("$[0].dishes[0].name").value("Kanarischer Flan"))
                .andExpect(jsonPath("$[0].dishes[0].description").value("Flan canario"));

        mockMvc.perform(get("/api/public/menu").param("lang", "fr"))
                .andExpect(jsonPath("$[0].name").value("Postres"))
                .andExpect(jsonPath("$[0].dishes[0].description").value("Flan canario"));
    }

    @Test
    void unsupportedOrMissingLanguageReturnsSpanish() throws Exception {
        translatedDish();

        mockMvc.perform(get("/api/public/menu").param("lang", "it"))
                .andExpect(jsonPath("$[0].name").value("Postres"));
        mockMvc.perform(get("/api/public/menu"))
                .andExpect(jsonPath("$[0].dishes[0].description").value("Flan canario"));
        mockMvc.perform(get("/api/public/menu").param("lang", "en-GB"))
                .andExpect(jsonPath("$[0].name").value("Desserts"));
    }

    @Test
    void adminSavesAndReturnsDishTranslations() throws Exception {
        Category category = category("Carnes");
        String auth = adminAuthorization();

        String body = mockMvc.perform(post("/api/admin/dishes")
                        .header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "categoryId", category.getId(),
                                "name", "Carne fiesta",
                                "description", "Cochino adobado",
                                "price", 8.5,
                                "available", true,
                                "allergens", List.of(),
                                "translations", Map.of(
                                        "en", Map.of("description", "  Marinated pork  "),
                                        "fr", Map.of("name", "", "description", "")))))) // vacía: no se guarda
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.translations.en.description").value("Marinated pork"))
                .andExpect(jsonPath("$.translations.fr").doesNotExist())
                .andReturn().getResponse().getContentAsString();
        long id = readJson(body).get("id").asLong();

        // Sin "translations" en la petición se conservan las que había (p. ej. al marcar un plato como agotado)
        mockMvc.perform(put("/api/admin/dishes/{id}", id)
                        .header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "categoryId", category.getId(),
                                "name", "Carne fiesta",
                                "price", 8.5,
                                "available", false))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.translations.en.description").value("Marinated pork"));
    }

    @Test
    void translationInBaseOrUnknownLanguageIsRejected() throws Exception {
        Category category = category("Vinos");
        mockMvc.perform(post("/api/admin/dishes")
                        .header("Authorization", adminAuthorization())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "categoryId", category.getId(),
                                "name", "Vaso de vino",
                                "price", 1.5,
                                "available", true,
                                "translations", Map.of("it", Map.of("name", "Bicchiere"))))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void adminSavesCategoryTranslations() throws Exception {
        mockMvc.perform(post("/api/admin/categories")
                        .header("Authorization", adminAuthorization())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "name", "Vino del país",
                                "position", 4,
                                "translations", Map.of("en", "Local wine", "de", " ")))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.translations.en").value("Local wine"))
                .andExpect(jsonPath("$.translations.de").doesNotExist());
    }

    @Test
    void settingsArePublic() throws Exception {
        mockMvc.perform(get("/api/public/settings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").isString())
                .andExpect(jsonPath("$.theme").isString())
                .andExpect(jsonPath("$.languages[0]").value("es"));
    }
}
