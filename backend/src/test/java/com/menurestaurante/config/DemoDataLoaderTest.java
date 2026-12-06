package com.menurestaurante.config;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * La carta de demostración (Guachinche La Tea) se carga completa y traducida. Usa su propia base de datos en
 * memoria para no dejar la carta de demo en la que comparten los demás tests.
 */
@SpringBootTest(properties = {
        "app.demo-data=true",
        "spring.datasource.url=jdbc:h2:mem:demodata;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DEFAULT_NULL_ORDERING=HIGH"
})
@AutoConfigureMockMvc
@DirtiesContext
class DemoDataLoaderTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void loadsLaTeaMenuInFourLanguages() throws Exception {
        mockMvc.perform(get("/api/public/menu"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(4))
                .andExpect(jsonPath("$[0].name").value("Para empezar"))
                .andExpect(jsonPath("$[0].dishes.length()").value(4));

        mockMvc.perform(get("/api/public/menu").param("lang", "de"))
                .andExpect(jsonPath("$[3].name").value("Landwein"))
                // Los nombres de los platos canarios se quedan en español
                .andExpect(jsonPath("$[3].dishes[?(@.name == 'Jarra de litro')].description").value("Ein Liter Hauswein."));

        mockMvc.perform(get("/api/public/tables/{token}", DemoDataLoader.DEMO_TABLE_TOKEN))
                .andExpect(status().isOk());
    }
}
