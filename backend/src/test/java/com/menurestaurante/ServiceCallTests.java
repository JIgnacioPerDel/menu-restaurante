package com.menurestaurante;

import com.menurestaurante.model.RestaurantTable;
import com.menurestaurante.service.ServiceCallService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;

import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ServiceCallTests extends IntegrationTest {

    @Autowired
    private ServiceCallService callService;

    @AfterEach
    void clearCalls() {
        // Los avisos viven en memoria y no se deshacen con el rollback del test
        callService.findAll().forEach(call -> callService.dismiss(call.tableId(), call.type()));
    }

    private void callFrom(RestaurantTable table, String type) throws Exception {
        mockMvc.perform(post("/api/public/tables/{token}/calls", table.getToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("type", type))))
                .andExpect(status().isAccepted());
    }

    @Test
    void customerCallsAndStaffSeesAndDismissesIt() throws Exception {
        RestaurantTable table = table("Mesa 3", true);
        String auth = adminAuthorization();

        callFrom(table, "BILL");
        callFrom(table, "BILL"); // pulsar dos veces no duplica

        mockMvc.perform(get("/api/admin/calls").header("Authorization", auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].tableName").value("Mesa 3"))
                .andExpect(jsonPath("$[0].type").value("BILL"));
        mockMvc.perform(get("/api/public/tables/{token}/calls", table.getToken()))
                .andExpect(jsonPath("$[0]").value("BILL"));

        mockMvc.perform(delete("/api/admin/calls/{tableId}/BILL", table.getId()).header("Authorization", auth))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/public/tables/{token}/calls", table.getToken()))
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void inactiveOrUnknownTablesCannotCall() throws Exception {
        RestaurantTable closed = table("Terraza 1", false);

        mockMvc.perform(post("/api/public/tables/{token}/calls", closed.getToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("type", "WAITER"))))
                .andExpect(status().isConflict());
        mockMvc.perform(post("/api/public/tables/{token}/calls", "no-existe")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("type", "WAITER"))))
                .andExpect(status().isNotFound());
    }

    @Test
    void callTypeIsRequired() throws Exception {
        RestaurantTable table = table("Mesa 4", true);
        mockMvc.perform(post("/api/public/tables/{token}/calls", table.getToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void onlyStaffCanSeeAllCalls() throws Exception {
        mockMvc.perform(get("/api/admin/calls")).andExpect(status().isUnauthorized());
    }
}
