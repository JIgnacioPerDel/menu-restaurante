package com.menurestaurante;

import com.menurestaurante.model.Category;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class MenuTests extends IntegrationTest {

    @Test
    void publicMenuShowsSoldOutDishesAndHidesEmptyCategories() throws Exception {
        Category starters = category("Entrantes");
        category("Vacía");
        dish(starters, "Bravas", "6.00", true);
        dish(starters, "Croquetas", "5.00", false);

        mockMvc.perform(get("/api/public/menu"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("Entrantes"))
                .andExpect(jsonPath("$[0].dishes.length()").value(2))
                .andExpect(jsonPath("$[0].dishes[0].name").value("Bravas"))
                .andExpect(jsonPath("$[0].dishes[0].available").value(true))
                .andExpect(jsonPath("$[0].dishes[1].name").value("Croquetas"))
                .andExpect(jsonPath("$[0].dishes[1].available").value(false));
    }

    @Test
    void dishesFollowTheirPositionAndThenTheirName() throws Exception {
        Category starters = category("Entrantes");
        dish(starters, "Arepas", "4.00", true).setPosition(3);
        dish(starters, "Papas", "4.50", true).setPosition(1);
        dish(starters, "Queso", "6.50", true).setPosition(1);
        dishRepository.flush();

        mockMvc.perform(get("/api/public/menu"))
                .andExpect(jsonPath("$[0].dishes[0].name").value("Papas"))
                .andExpect(jsonPath("$[0].dishes[1].name").value("Queso"))
                .andExpect(jsonPath("$[0].dishes[2].name").value("Arepas"))
                .andExpect(jsonPath("$[0].dishes[0].position").value(1));
    }

    @Test
    void positionIsKeptWhenTheRequestDoesNotSendIt() throws Exception {
        Category category = category("Postres");
        var dish = dish(category, "Quesillo", "3.50", true);
        dish.setPosition(4);
        dishRepository.flush();

        mockMvc.perform(put("/api/admin/dishes/{id}", dish.getId())
                        .header("Authorization", adminAuthorization())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "categoryId", category.getId(),
                                "name", "Quesillo",
                                "price", 3.5,
                                "available", false))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.position").value(4));
    }

    @Test
    void adminCreatesDishWithAllergens() throws Exception {
        Category category = category("Postres");
        mockMvc.perform(post("/api/admin/dishes")
                        .header("Authorization", adminAuthorization())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "categoryId", category.getId(),
                                "name", "Tarta de queso",
                                "price", 6.5,
                                "available", true,
                                "allergens", new String[]{"MILK", "EGGS"}))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.allergens.length()").value(2));
    }

    @Test
    void categoryWithDishesCannotBeDeleted() throws Exception {
        Category category = category("Principales");
        dish(category, "Solomillo", "22.00", true);

        mockMvc.perform(delete("/api/admin/categories/{id}", category.getId())
                        .header("Authorization", adminAuthorization()))
                .andExpect(status().isConflict());
    }
}
