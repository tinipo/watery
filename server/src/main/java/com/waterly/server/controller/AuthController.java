package com.waterly.server.controller;

import com.waterly.server.dto.LoginRequest;
import com.waterly.server.dto.LoginResponse;
import com.waterly.server.service.AuthService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<LoginResponse> register(@RequestBody LoginRequest request) {
        log.info(">>> [REGISTER] Получен запрос: login='{}', password длина={}", 
                request.getLogin(), 
                request.getPassword() != null ? request.getPassword().length() : "null");
        try {
            LoginResponse response = authService.register(request);
            log.info("<<< [REGISTER] Ответ: success={}, userId={}, message='{}'",
                    response.isSuccess(), response.getUserId(), response.getMessage());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("!!! [REGISTER] ОШИБКА при регистрации: {}", e.getMessage(), e);
            return ResponseEntity.ok(new LoginResponse(false, "Внутренняя ошибка сервера: " + e.getMessage()));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
        log.info(">>> [LOGIN] Получен запрос: login='{}'", request.getLogin());
        try {
            LoginResponse response = authService.login(request);
            log.info("<<< [LOGIN] Ответ: success={}, userId={}, message='{}'",
                    response.isSuccess(), response.getUserId(), response.getMessage());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("!!! [LOGIN] ОШИБКА при входе: {}", e.getMessage(), e);
            return ResponseEntity.ok(new LoginResponse(false, "Внутренняя ошибка сервера: " + e.getMessage()));
        }
    }
}
