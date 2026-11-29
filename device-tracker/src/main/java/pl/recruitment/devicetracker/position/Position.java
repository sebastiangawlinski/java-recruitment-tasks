package pl.recruitment.devicetracker.position;

import java.time.Instant;
import java.util.Objects;

/**
 * Pozycja GPS urządzenia.
 *
 * @param recordedAt kiedy urządzenie zmierzyło pozycję (czas z urządzenia)
 * @param receivedAt kiedy serwer ją przyjął
 */
public record Position(String deviceIdentifier,
                       double latitude,
                       double longitude,
                       Instant recordedAt,
                       Instant receivedAt) {

    public Position {
        Objects.requireNonNull(deviceIdentifier);
        Objects.requireNonNull(recordedAt);
        Objects.requireNonNull(receivedAt);
        if (latitude < -90 || latitude > 90) {
            throw new IllegalArgumentException("Latitude must be between -90 and 90");
        }
        if (longitude < -180 || longitude > 180) {
            throw new IllegalArgumentException("Longitude must be between -180 and 180");
        }
    }
}
