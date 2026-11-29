package pl.recruitment.devicetracker.position.api;

import pl.recruitment.devicetracker.position.Position;

import java.time.Instant;

public record PositionResponse(String deviceIdentifier,
                               double latitude,
                               double longitude,
                               Instant recordedAt,
                               Instant receivedAt) {

    static PositionResponse from(Position position) {
        return new PositionResponse(position.deviceIdentifier(), position.latitude(), position.longitude(),
                position.recordedAt(), position.receivedAt());
    }
}
