package com.example.shipping.common.dto;

import java.time.LocalDateTime;

public record ErrorResponseDTO(
        LocalDateTime timestamp,
        String errorCode,
        String message) {
}
