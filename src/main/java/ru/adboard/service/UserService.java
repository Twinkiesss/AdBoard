
package ru.adboard.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.adboard.dto.UserRegistrationRequest;
import ru.adboard.entity.UserEntity;
import ru.adboard.exception.NotFoundException;
import ru.adboard.repository.UserRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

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
}
