package pl.mewash.contentpocketauth.auth.model;

import com.github.f4b6a3.ulid.UlidCreator;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@Getter @Builder @NoArgsConstructor @AllArgsConstructor
public class User {

    @Id
    @Column(length = 26)
    private String id;
    @PrePersist
    private void generateId() {
        if (id == null) id = UlidCreator.getUlid().toString();
    }

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    @Column(nullable = false, unique = true, length = 50)
    private String email;

    @Column(nullable = false)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Setter private Role role;

    @Column(nullable = false)
    @Setter private boolean activated = false;

    @Setter private LocalDateTime activationExpiryDate;

    @OneToOne
    @JoinColumn(name = "activation_code_id", referencedColumnName = "id", unique = true)
    @Setter private Activation activation;
}
