package com.menurestaurante.dto;

import com.menurestaurante.model.ServiceCallType;

import java.time.Instant;

/** Aviso de una mesa pendiente de atender. */
public record ServiceCallResponse(Long tableId, String tableName, ServiceCallType type, Instant createdAt) {
}
