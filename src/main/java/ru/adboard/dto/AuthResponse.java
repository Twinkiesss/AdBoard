
package ru.adboard.dto;

public record AuthResponse(
        String token,
        String tokenType,
        UserResponse user
) {
}
