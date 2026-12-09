package com.menurestaurante.service;

import com.menurestaurante.dto.ServiceCallResponse;
import com.menurestaurante.model.RestaurantTable;
import com.menurestaurante.model.ServiceCallType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Avisos de «llamar al camarero» y «pedir la cuenta». Se guardan solo en memoria: son de usar y tirar,
 * y si el servidor se reinicia basta con que el cliente vuelva a pulsar. Con varias instancias del backend
 * habría que moverlos a la base de datos.
 * <p>
 * Cada mesa tiene como mucho un aviso de cada tipo: pulsar otra vez no lo duplica ni le quita antigüedad.
 * Los avisos que nadie atiende caducan a la hora.
 */
@Service
public class ServiceCallService {

    static final Duration EXPIRY = Duration.ofHours(1);

    private final TableService tableService;
    private final Clock clock;
    private final Map<Key, ServiceCallResponse> calls = new ConcurrentHashMap<>();

    @Autowired
    public ServiceCallService(TableService tableService) {
        this(tableService, Clock.systemUTC());
    }

    ServiceCallService(TableService tableService, Clock clock) {
        this.tableService = tableService;
        this.clock = clock;
    }

    /** El cliente avisa desde su mesa. La mesa tiene que estar activa. */
    public ServiceCallResponse call(String tableToken, ServiceCallType type) {
        RestaurantTable table = tableService.getActiveByToken(tableToken);
        return calls.computeIfAbsent(new Key(table.getId(), type),
                key -> new ServiceCallResponse(table.getId(), table.getName(), type, clock.instant()));
    }

    /** Avisos pendientes de una mesa, para que el cliente vea que ya ha avisado. */
    public List<ServiceCallType> findTypesForTable(String tableToken) {
        Long tableId = tableService.getByToken(tableToken).getId();
        return active().stream()
                .filter(call -> call.tableId().equals(tableId))
                .map(ServiceCallResponse::type)
                .sorted()
                .toList();
    }

    /** Avisos pendientes de todo el local, del más antiguo al más reciente. */
    public List<ServiceCallResponse> findAll() {
        return active().stream().sorted(Comparator.comparing(ServiceCallResponse::createdAt)).toList();
    }

    /** El personal marca el aviso como atendido. Si ya no existía, no pasa nada. */
    public void dismiss(Long tableId, ServiceCallType type) {
        calls.remove(new Key(tableId, type));
    }

    private List<ServiceCallResponse> active() {
        Instant limit = clock.instant().minus(EXPIRY);
        calls.values().removeIf(call -> call.createdAt().isBefore(limit));
        return List.copyOf(calls.values());
    }

    private record Key(Long tableId, ServiceCallType type) {
    }
}
