
package ru.adboard.dto;

import ru.adboard.entity.UserEntity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record UserResponse(
        Long id,
        String login,
        String role,
        BigDecimal balance,
        LocalDateTime createdAt
) {
    public static UserResponse fromEntity(UserEntity user) {
        return new UserResponse(
                user.getId(),
                user.getLogin(),
                user.getRole(),
                user.getBalance(),
                user.getCreatedAt()
        );
    }
}
