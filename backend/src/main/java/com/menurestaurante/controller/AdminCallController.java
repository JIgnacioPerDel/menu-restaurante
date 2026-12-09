package com.menurestaurante.controller;

import com.menurestaurante.dto.ServiceCallResponse;
import com.menurestaurante.model.ServiceCallType;
import com.menurestaurante.service.ServiceCallService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Avisos de las mesas (camarero y cuenta) para el tablero de pedidos. */
@RestController
@RequestMapping("/api/admin/calls")
public class AdminCallController {

    private final ServiceCallService callService;

    public AdminCallController(ServiceCallService callService) {
        this.callService = callService;
    }

    @GetMapping
    public List<ServiceCallResponse> calls() {
        return callService.findAll();
    }

    @DeleteMapping("/{tableId}/{type}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void dismiss(@PathVariable Long tableId, @PathVariable ServiceCallType type) {
        callService.dismiss(tableId, type);
    }
}
