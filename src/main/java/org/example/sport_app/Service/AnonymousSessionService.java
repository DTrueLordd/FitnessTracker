package org.example.sport_app.Service;

import lombok.RequiredArgsConstructor;
import org.example.sport_app.DTO.Response.AnonymousSessionResponse;
import org.example.sport_app.Entity.User;
import org.example.sport_app.Enum.UserRole;
import org.example.sport_app.JWT.JwtUtils;
import org.example.sport_app.Repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AnonymousSessionService {


    private final UserRepository userRepository;
    private final JwtUtils jwtUtils;

    @Value("${app.anonymous.lifetime-days:7}")
    private long lifetimeDays;

    @Transactional
    public AnonymousSessionResponse createAnonymousSession() {
        User tempUser = User.builder()
                .role(UserRole.ROLE_TEMP_USER)
                .expiresAt(LocalDateTime.now().plusDays(lifetimeDays))
                .build();

        tempUser = userRepository.save(tempUser);

        String token = jwtUtils.generateAnonymousToken(tempUser.getId());

        return new AnonymousSessionResponse(
                token,
                tempUser.getId().toString(),
                "Session created. Save your work within " + lifetimeDays + " days!"
        );
    }
}
