package com.waterly.server.service;

import com.waterly.server.dto.LoginRequest;
import com.waterly.server.dto.LoginResponse;
import com.waterly.server.model.User;
import com.waterly.server.model.UserCoins;
import com.waterly.server.repository.UserCoinsRepository;
import com.waterly.server.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private final UserRepository userRepository;
    private final UserCoinsRepository userCoinsRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository, UserCoinsRepository userCoinsRepository) {
        this.userRepository = userRepository;
        this.userCoinsRepository = userCoinsRepository;
        this.passwordEncoder = new BCryptPasswordEncoder();
        log.info("[AuthService] Инициализирован. BCryptPasswordEncoder создан.");
    }

    @Transactional
    public LoginResponse register(LoginRequest request) {
        log.info("[REGISTER] Начало регистрации для login='{}'", request.getLogin());

        if (request.getLogin() == null || request.getLogin().trim().isEmpty()
                || request.getPassword() == null || request.getPassword().trim().isEmpty()) {
            log.warn("[REGISTER] Пустые поля: login={}, password={}",
                    request.getLogin(), request.getPassword() != null ? "(не пуст)" : "null");
            return new LoginResponse(false, "Заполните все поля");
        }

        log.info("[REGISTER] Проверяем уникальность логина '{}'...", request.getLogin().trim());
        try {
            boolean exists = userRepository.existsByLogin(request.getLogin().trim());
            log.info("[REGISTER] Логин '{}' существует: {}", request.getLogin().trim(), exists);
            if (exists) {
                return new LoginResponse(false, "Логин уже занят");
            }
        } catch (Exception e) {
            log.error("[REGISTER] ОШИБКА при проверке логина в БД: {}", e.getMessage(), e);
            return new LoginResponse(false, "Ошибка БД при проверке логина: " + e.getMessage());
        }

        log.info("[REGISTER] Хешируем пароль BCrypt...");
        String hash;
        try {
            hash = passwordEncoder.encode(request.getPassword());
            log.info("[REGISTER] Пароль захеширован. Длина хеша: {}", hash.length());
        } catch (Exception e) {
            log.error("[REGISTER] ОШИБКА хеширования пароля: {}", e.getMessage(), e);
            return new LoginResponse(false, "Ошибка хеширования: " + e.getMessage());
        }

        log.info("[REGISTER] Сохраняем пользователя в БД...");
        User user;
        try {
            user = new User(request.getLogin().trim(), hash);
            user = userRepository.save(user);
            log.info("[REGISTER] Пользователь сохранён. ID={}", user.getId());
        } catch (Exception e) {
            log.error("[REGISTER] ОШИБКА сохранения пользователя в БД: {}", e.getMessage(), e);
            return new LoginResponse(false, "Ошибка сохранения в БД: " + e.getMessage());
        }

        log.info("[REGISTER] Создаём кошелёк для userId={}...", user.getId());
        try {
            userRepository.flush();
            UserCoins coins = new UserCoins(user.getId(), 50);
            userCoinsRepository.save(coins);
            log.info("[REGISTER] Кошелёк создан. Баланс: 50");
        } catch (Exception e) {
            log.error("[REGISTER] ОШИБКА создания кошелька: {}", e.getMessage(), e);
        }

        String token = UUID.randomUUID().toString();
        log.info("[REGISTER] ✅ Регистрация завершена! userId={}, token={}", user.getId(), token);
        return new LoginResponse(true, user.getId(), token);
    }

    public LoginResponse login(LoginRequest request) {
        log.info("[LOGIN] Начало входа для login='{}'", request.getLogin());

        if (request.getLogin() == null || request.getPassword() == null) {
            log.warn("[LOGIN] Пустые поля");
            return new LoginResponse(false, "Заполните все поля");
        }

        log.info("[LOGIN] Ищем пользователя '{}'...", request.getLogin().trim());
        Optional<User> userOpt;
        try {
            userOpt = userRepository.findByLogin(request.getLogin().trim());
            log.info("[LOGIN] Пользователь найден: {}", userOpt.isPresent());
        } catch (Exception e) {
            log.error("[LOGIN] ОШИБКА поиска в БД: {}", e.getMessage(), e);
            return new LoginResponse(false, "Ошибка БД: " + e.getMessage());
        }

        if (userOpt.isEmpty()) {
            return new LoginResponse(false, "Неверный логин или пароль");
        }

        User user = userOpt.get();
        log.info("[LOGIN] Проверяем пароль для userId={}...", user.getId());

        try {
            boolean matches = passwordEncoder.matches(request.getPassword(), user.getPasswordHash());
            log.info("[LOGIN] Пароль совпадает: {}", matches);
            if (!matches) {
                return new LoginResponse(false, "Неверный логин или пароль");
            }
        } catch (Exception e) {
            log.error("[LOGIN] ОШИБКА проверки пароля: {}", e.getMessage(), e);
            return new LoginResponse(false, "Ошибка проверки пароля: " + e.getMessage());
        }

        String token = UUID.randomUUID().toString();
        log.info("[LOGIN] ✅ Вход успешен! userId={}, token={}", user.getId(), token);
        return new LoginResponse(true, user.getId(), token);
    }
}
