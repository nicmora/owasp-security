package pe.seek.owaspsecurity.dto;

public record AuthResponse(
        String token,
        String tokenType,
        long expiresIn
) {}

