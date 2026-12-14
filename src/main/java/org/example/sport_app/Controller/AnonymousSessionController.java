package org.example.sport_app.Controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.example.sport_app.DTO.Response.AnonymousSessionResponse;
import org.example.sport_app.Service.AnonymousSessionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@AllArgsConstructor
@RestController
@RequestMapping("/api/v1/anon")
@Tag(name = "Anonymous Session", description = "Создание временных (анонимных) пользовательских сессий")
public class AnonymousSessionController {
    private final AnonymousSessionService sessionService;

    @PostMapping("/session")
    @SecurityRequirements
    @Operation(summary = "Создать временную сессию", description = "Создаёт временного пользователя (ROLE_TEMP_USER) и возвращает JWT-токен")
    public ResponseEntity<AnonymousSessionResponse> createSession() {
        return ResponseEntity.status(HttpStatus.CREATED).body(sessionService.createAnonymousSession());
    }
}

