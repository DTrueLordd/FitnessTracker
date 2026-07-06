package org.example.sport_app.Entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.example.sport_app.Enum.Muscle;

import java.util.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class Exercise {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private String name;

    @ElementCollection(targetClass = Muscle.class)
    @Enumerated(value = EnumType.STRING)
    private Set<Muscle> muscles = new HashSet<>();

    private String description;

    @ManyToOne(
            fetch = FetchType.LAZY)
    private User user;


    public Exercise(String name) {
        this.setName(name);
    }
}
