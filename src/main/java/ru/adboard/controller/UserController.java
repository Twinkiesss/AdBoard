
package ru.adboard.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.adboard.dto.UserRegistrationRequest;
import ru.adboard.dto.UserResponse;
import ru.adboard.entity.UserEntity;
import ru.adboard.service.UserService;
import org.springframework.security.access.prepost.PreAuthorize;
import ru.adboard.dto.TopUpRequest;
import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UserResponse>> findAll() {
        List<UserResponse> users = userService.findAll()
                .stream()
                .map(UserResponse::fromEntity)
                .toList();

        return ResponseEntity.ok(users);
    }

    @GetMapping("/{id}")
    @PreAuthorize("@userAccess.isOwner(#p0, authentication) or hasRole('ADMIN')")
    public ResponseEntity<UserResponse> findById(@PathVariable Long id) {
        UserEntity user = userService.findById(id);
        return ResponseEntity.ok(UserResponse.fromEntity(user));
    }

    @GetMapping("/{id}/balance")
    @PreAuthorize("@userAccess.isOwner(#p0, authentication) or hasRole('ADMIN')")
    public ResponseEntity<BigDecimal> getBalance(@PathVariable Long id) {
        return ResponseEntity.ok(userService.getBalance(id));
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(
            @Valid @RequestBody UserRegistrationRequest request
    ) {
        UserEntity user = userService.register(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(UserResponse.fromEntity(user));
    }

    @PostMapping("/{id}/top-up")
    @PreAuthorize("@userAccess.isOwner(#p0, authentication) or hasRole('ADMIN')")
    public ResponseEntity<BigDecimal> topUp(
            @PathVariable Long id,
            @Valid @RequestBody TopUpRequest request
    ) {
        return ResponseEntity.ok(
                userService.topUp(id, request.amount())
        );
    }
}
