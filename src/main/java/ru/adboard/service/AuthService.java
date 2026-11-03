
package ru.adboard.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import ru.adboard.dto.AuthRequest;
import ru.adboard.dto.AuthResponse;
import ru.adboard.dto.UserResponse;
import ru.adboard.entity.UserEntity;
import ru.adboard.repository.UserRepository;
import ru.adboard.security.JwtService;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthResponse login(AuthRequest request) {
        UserEntity user = userRepository.findByLogin(request.login())
                .orElseThrow(() -> new BadCredentialsException(
                        "Неверный логин или пароль"
                ));

        if (!passwordEncoder.matches(
                request.password(),
                user.getPasswordHash()
        )) {
            throw new BadCredentialsException(
                    "Неверный логин или пароль"
            );
        }

        String token = jwtService.generateToken(user.getLogin());

        return new AuthResponse(
                token,
                "Bearer",
                UserResponse.fromEntity(user)
        );
    }
}
