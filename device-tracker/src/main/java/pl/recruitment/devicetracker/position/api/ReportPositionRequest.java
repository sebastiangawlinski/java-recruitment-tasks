package pl.recruitment.devicetracker.position.api;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;

/**
 * @param recordedAt czas pomiaru na urządzeniu, ISO-8601 (np. {@code 2026-11-29T17:00:00Z})
 */
public record ReportPositionRequest(
        @NotNull
        @DecimalMin("-90.0")
        @DecimalMax("90.0")
        Double latitude,

        @NotNull
        @DecimalMin("-180.0")
        @DecimalMax("180.0")
        Double longitude,

        @NotNull
        Instant recordedAt
) {
}
