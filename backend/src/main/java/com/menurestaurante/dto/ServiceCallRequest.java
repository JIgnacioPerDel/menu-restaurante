package com.menurestaurante.dto;

import com.menurestaurante.model.ServiceCallType;
import jakarta.validation.constraints.NotNull;

public record ServiceCallRequest(@NotNull ServiceCallType type) {
}
