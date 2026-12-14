package org.example.sport_app.Controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.example.sport_app.DTO.Request.ConvertRequest;
import org.example.sport_app.JWT.UserPrincipal;
import org.example.sport_app.Service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.UUID;

@RestController
@AllArgsConstructor
@RequestMapping("/api/v1/user")
@Tag(name = "User", description = "Управление аккаунтом и конвертация временного пользователя")
public class UserController {
    private final UserService userService;

    @PostMapping("/convert")
    @Operation(summary = "Конвертировать временного пользователя в постоянного", description = "Доступно только для ROLE_TEMP_USER. Сохраняет все тренировки и выдаёт новый JWT (ROLE_USER)")
    public ResponseEntity<Map<String, String>> convertToFullUser(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @Valid @RequestBody ConvertRequest request) {
        UUID userId = userPrincipal.getId();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(userService.convertToFullUser(userId, request));
    }
}

