package pl.mewash.contentpocketauth.auth.model;

import com.github.f4b6a3.ulid.UlidCreator;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "activation_codes")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "type", discriminatorType = DiscriminatorType.STRING)
@Getter @NoArgsConstructor(access = AccessLevel.PROTECTED)
//public sealed abstract class Activation permits TemporaryActivation, PermanentActivation{
public abstract class Activation {

    @Id
    @Column(length = 26)
    private String id;
    @PrePersist
    private void generateId() {
        if (id == null) id = UlidCreator.getUlid().toString();
    }

    @Column(nullable = false, unique = true, length = 12)
    private String code;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Setter(AccessLevel.PUBLIC)
    private Status status;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Setter(AccessLevel.PUBLIC)
    private LocalDateTime assignedAt;

    @OneToOne(mappedBy = "activation")
    @Setter(AccessLevel.PROTECTED)
    private User user;

    protected Activation(String code, Status status) {
        this.code = code;
        this.status = status != null ? status : Status.AVAILABLE;
        this.createdAt = LocalDateTime.now();
    }

    public abstract String getPeriodDescription();

    public static Activation of(String code, Type type, TemporaryActivation.Period period) {
        return switch (type){
            case PERMANENT -> new PermanentActivation(code);
            case TEMPORARY -> new TemporaryActivation(code, period);
        };
    }

    @RequiredArgsConstructor
    public enum Type {
        PERMANENT(PermanentActivation.class),
        TEMPORARY(TemporaryActivation.class),;

        @Getter public final Class<? extends Activation> targetClass;
    }

    public enum Status {
        AVAILABLE,
        RESERVED,
        USED;
    }
}
