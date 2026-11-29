package pl.recruitment.devicetracker.device;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import org.springframework.data.domain.Persistable;

import java.time.Instant;
import java.util.Objects;

/**
 * Zarejestrowane urządzenie mobilne.
 * <p>
 * Identyfikator nadaje urządzenie, więc encja implementuje {@link Persistable}:
 * bez tego {@code save()} przy istniejącym identyfikatorze zrobiłby cichy UPDATE
 * zamiast zgłosić konflikt.
 */
@Entity
@Table(name = "devices")
public class Device implements Persistable<String> {

    @Id
    private String identifier;

    @Column(nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DeviceType type;

    @Column(name = "registered_at", nullable = false)
    private Instant registeredAt;

    @Transient
    private boolean isNew;

    protected Device() {
        // wymagany przez JPA
    }

    private Device(String identifier, String name, DeviceType type, Instant registeredAt) {
        this.identifier = Objects.requireNonNull(identifier);
        this.name = Objects.requireNonNull(name);
        this.type = Objects.requireNonNull(type);
        this.registeredAt = Objects.requireNonNull(registeredAt);
        this.isNew = true;
    }

    static Device register(String identifier, String name, DeviceType type, Instant registeredAt) {
        return new Device(identifier, name, type, registeredAt);
    }

    @Override
    public String getId() {
        return identifier;
    }

    @Override
    public boolean isNew() {
        return isNew;
    }

    public String identifier() {
        return identifier;
    }

    public String name() {
        return name;
    }

    public DeviceType type() {
        return type;
    }

    public Instant registeredAt() {
        return registeredAt;
    }
}
