package com.menurestaurante.controller;

import com.menurestaurante.dto.CreateOrderRequest;
import com.menurestaurante.dto.MenuCategoryResponse;
import com.menurestaurante.dto.OrderResponse;
import com.menurestaurante.dto.PublicTableResponse;
import com.menurestaurante.dto.ServiceCallRequest;
import com.menurestaurante.dto.ServiceCallResponse;
import com.menurestaurante.model.ServiceCallType;
import com.menurestaurante.service.ServiceCallService;
import com.menurestaurante.dto.SettingsResponse;
import com.menurestaurante.config.AppProperties;
import com.menurestaurante.service.MenuService;
import com.menurestaurante.service.OrderService;
import com.menurestaurante.service.TableService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * API pública: la carta y los pedidos de los clientes. Para pedir hace falta el token de la mesa (QR).
 */
@RestController
@RequestMapping("/api/public")
public class PublicController {

    private final MenuService menuService;
    private final TableService tableService;
    private final OrderService orderService;
    private final ServiceCallService callService;
    private final AppProperties properties;

    public PublicController(MenuService menuService, TableService tableService, OrderService orderService,
                            ServiceCallService callService, AppProperties properties) {
        this.menuService = menuService;
        this.tableService = tableService;
        this.orderService = orderService;
        this.callService = callService;
        this.properties = properties;
    }

    /** Nombre, tema e idiomas del restaurante. */
    @GetMapping("/settings")
    public SettingsResponse settings() {
        AppProperties.Restaurant restaurant = properties.restaurant();
        return new SettingsResponse(restaurant.name(), restaurant.theme(), restaurant.demo(), restaurant.languages());
    }

    /** Carta en el idioma pedido (?lang=en). Sin idioma o con uno no soportado, en español. */
    @GetMapping("/menu")
    public List<MenuCategoryResponse> menu(@RequestParam(required = false) String lang) {
        return menuService.getPublicMenu(lang);
    }

    @GetMapping("/tables/{token}")
    public PublicTableResponse table(@PathVariable String token) {
        return tableService.findByToken(token);
    }

    @PostMapping("/tables/{token}/orders")
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse createOrder(@PathVariable String token, @Valid @RequestBody CreateOrderRequest request) {
        return orderService.create(token, request);
    }

    @GetMapping("/tables/{token}/orders")
    public List<OrderResponse> myOrders(@PathVariable String token, @RequestParam List<Long> ids) {
        return orderService.findForTable(token, ids);
    }

    /** Llamar al camarero o pedir la cuenta desde la mesa. */
    @PostMapping("/tables/{token}/calls")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public ServiceCallResponse call(@PathVariable String token, @Valid @RequestBody ServiceCallRequest request) {
        return callService.call(token, request.type());
    }

    /** Avisos de esta mesa que el personal todavía no ha atendido. */
    @GetMapping("/tables/{token}/calls")
    public List<ServiceCallType> pendingCalls(@PathVariable String token) {
        return callService.findTypesForTable(token);
    }
}
