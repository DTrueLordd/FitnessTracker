package org.example.sport_app.Entity;

import jakarta.persistence.*;
import lombok.*;
import org.example.sport_app.Enum.UserRole;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Builder
@Entity
@Getter
@Setter
@Table(name = "users")
@NoArgsConstructor
@AllArgsConstructor
public class User {
    @Id
    @GeneratedValue
    private UUID id;

    @Column(unique = true)
    private String email;

    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserRole role;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    private LocalDateTime expiresAt; // Для анонимных пользователей

    @Builder.Default
    private boolean converted = false;


    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Workout> workouts;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        if (role == UserRole.ROLE_TEMP_USER && expiresAt == null) {
            expiresAt = createdAt.plusDays(7); // Аноним живёт 7 дней по умолчанию
        }
    }
}