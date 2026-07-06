package org.example.sport_app.Service;


import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.example.sport_app.DTO.Request.ConvertRequest;
import org.example.sport_app.Entity.User;
import org.example.sport_app.Enum.UserRole;
import org.example.sport_app.JWT.JwtUtils;
import org.example.sport_app.Repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;

    @Transactional
    public Map<String, String> convertToFullUser(UUID userId, ConvertRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        if (user.isConverted()) {
            throw new IllegalStateException("User is already converted");
        }

        // Проверяем, не занят ли email
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email already in use");
        }

        // Конвертируем анонимного пользователя в полноценного
        user.setEmail(request.getEmail());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setRole(UserRole.ROLE_USER);
        user.setConverted(true);
        user.setExpiresAt(null); // Убираем срок действия

        userRepository.save(user);

        // Генерируем новый токен с расширенными правами
        String newToken = jwtUtils.generateUserToken(user.getId(), user.getRole());

        return Map.of(
                "token", newToken,
                "message", "Account successfully created! All your data is now permanent."
        );
    }


}
