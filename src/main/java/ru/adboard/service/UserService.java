
package ru.adboard.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.adboard.dto.UserRegistrationRequest;
import ru.adboard.entity.UserEntity;
import ru.adboard.exception.NotFoundException;
import ru.adboard.repository.UserRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import java.math.RoundingMode;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JdbcTemplate jdbcTemplate;

    public List<UserEntity> findAll() {
        return userRepository.findAll();
    }

    public UserEntity findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(
                        "Пользователь с id " + id + " не найден"
                ));
    }

    public UserEntity findByLogin(String login) {
        return userRepository.findByLogin(login)
                .orElseThrow(() -> new NotFoundException(
                        "Пользователь с логином " + login + " не найден"
                ));
    }

    public boolean existsByLogin(String login) {
        return userRepository.existsByLogin(login);
    }

    @Transactional
    public UserEntity register(UserRegistrationRequest request) {
        if (userRepository.existsByLogin(request.login())) {
            throw new IllegalArgumentException(
                    "Пользователь с таким логином уже существует"
            );
        }

        UserEntity user = new UserEntity();
        user.setLogin(request.login());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole("USER");
        user.setBalance(BigDecimal.ZERO);
        user.setCreatedAt(LocalDateTime.now());

        return userRepository.save(user);
    }

    @Transactional
    public UserEntity save(UserEntity user) {
        return userRepository.save(user);
    }

    @Transactional
    public void delete(Long id) {
        UserEntity user = findById(id);
        userRepository.delete(user);
    }

    public BigDecimal getBalance(Long id) {
        return findById(id).getBalance();
    }

    @Transactional
    public BigDecimal topUp(Long userId, BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Сумма пополнения должна быть больше нуля"
            );
        }

        try {
            amount = amount.setScale(2, RoundingMode.UNNECESSARY);
        } catch (ArithmeticException exception) {
            throw new IllegalArgumentException(
                    "Допускается не более двух знаков после запятой"
            );
        }

        int updated = jdbcTemplate.update("""
            INSERT INTO transactions
                (user_id, type, amount, balance_after, created_at)
            SELECT id, 'DEPOSIT', ?, balance + ?, NOW()
            FROM users
            WHERE id = ?
            """,
                amount, amount, userId
        );

        if (updated == 0) {
            throw new NotFoundException(
                    "Пользователь с id " + userId + " не найден"
            );
        }

        return jdbcTemplate.queryForObject(
                "SELECT balance FROM users WHERE id = ?",
                BigDecimal.class,
                userId
        );
    }
}
