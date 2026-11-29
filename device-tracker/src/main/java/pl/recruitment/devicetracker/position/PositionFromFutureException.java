package pl.recruitment.devicetracker.position;

import java.time.Instant;

public class PositionFromFutureException extends RuntimeException {

    public PositionFromFutureException(Instant recordedAt) {
        super("Position timestamp %s is in the future".formatted(recordedAt));
    }
}
