package org.example.sport_app.DTO.Response;

import lombok.AllArgsConstructor;
import lombok.Data;

@AllArgsConstructor
@Data
public class AnonymousSessionResponse {
    private String token;
    private String userId;
    private String message;
}
