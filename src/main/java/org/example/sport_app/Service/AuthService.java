package org.example.sport_app.Service;

import lombok.AllArgsConstructor;
import org.example.sport_app.DTO.Request.LoginRequest;
import org.example.sport_app.DTO.Response.AuthResponse;
import org.example.sport_app.Entity.User;
import org.example.sport_app.JWT.JwtUtils;
import org.example.sport_app.Repository.UserRepository;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
@AllArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;

    public AuthResponse login(LoginRequest request){
        String normalizedEmail = request.getEmail().trim().toLowerCase(Locale.ROOT);
        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new BadCredentialsException("Bad credentials"));

        boolean passwordMatches = passwordEncoder.matches(request.getPassword(), user.getPasswordHash());

        if (!passwordMatches) {
            throw new BadCredentialsException("Bad credentials");
        }

        String token = jwtUtils.generateUserToken(user.getId(), user.getRole());
        return new AuthResponse(token);
    }

}
