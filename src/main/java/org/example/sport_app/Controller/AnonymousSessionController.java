package org.example.sport_app.Controller;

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
public class AnonymousSessionController {
    private final AnonymousSessionService sessionService;

    @PostMapping("/session")
    public ResponseEntity<AnonymousSessionResponse> createSession() {
        return ResponseEntity.status(HttpStatus.CREATED).body(sessionService.createAnonymousSession());
    }
}

