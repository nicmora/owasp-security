package pe.seek.owaspsecurity.dto;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * DTO de salida para exponer productos de forma segura.
 */
public record ProductResponse(
        Long id,
        String name,
        String description,
        BigDecimal price,
        Instant createdAt
) {}

