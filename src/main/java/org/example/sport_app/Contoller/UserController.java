package org.example.sport_app.Contoller;

import lombok.AllArgsConstructor;
import org.example.sport_app.DTO.Request.ConvertRequest;
import org.example.sport_app.JWT.UserPrincipal;
import org.example.sport_app.Service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.UUID;

@RestController
@AllArgsConstructor
@RequestMapping("/api/v1/user/")
public class UserController {
    private final UserService userService;

    @PostMapping("/convert")
    public ResponseEntity<Map<String, String>> convertToFullUser(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @RequestBody ConvertRequest request) {
        UUID userId = userPrincipal.getId();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body((userService.convertToFullUser(userId, request)));
    }
}
