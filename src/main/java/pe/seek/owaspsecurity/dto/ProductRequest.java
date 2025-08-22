package pe.seek.owaspsecurity.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * DTO de entrada para crear/actualizar productos. Valida datos de entrada.
 */
public record ProductRequest(
        @NotBlank @Size(max = 100) String name,
        @Size(max = 255) String description,
        @Positive BigDecimal price
) {}

