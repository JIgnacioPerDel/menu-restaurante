package com.menurestaurante.dto;

import java.util.Map;

public record CategoryResponse(Long id, String name, int position, Map<String, String> translations) {
}
