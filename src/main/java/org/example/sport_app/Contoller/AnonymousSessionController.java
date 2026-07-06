package org.example.sport_app.Contoller;

import lombok.AllArgsConstructor;
import org.example.sport_app.DTO.Response.AnonymousSessionResponse;
import org.example.sport_app.Service.AnonymousSessionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@AllArgsConstructor
@RestController
public class AnonymousSessionController {
    private final AnonymousSessionService sessionService;

    @PostMapping({"/session", "/api/v1/anon/session"} )
    public ResponseEntity<AnonymousSessionResponse> createSession() {
        return ResponseEntity.ok(sessionService.createAnonymousSession());
    }
}
