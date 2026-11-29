package pl.recruitment.devicetracker.position;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.recruitment.devicetracker.device.DeviceNotFoundException;
import pl.recruitment.devicetracker.device.DeviceService;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
public class PositionService {

    /** Zegary urządzeń bywają lekko przestawione – akceptujemy niewielkie wyprzedzenie. */
    private static final Duration ALLOWED_CLOCK_SKEW = Duration.ofMinutes(5);

    private final PositionRepository repository;
    private final DeviceService deviceService;
    private final Clock clock;

    PositionService(PositionRepository repository, DeviceService deviceService, Clock clock) {
        this.repository = repository;
        this.deviceService = deviceService;
        this.clock = clock;
    }

    @Transactional
    public void report(String deviceIdentifier, double latitude, double longitude, Instant recordedAt) {
        Instant now = clock.instant().truncatedTo(ChronoUnit.MICROS);
        if (recordedAt.isAfter(now.plus(ALLOWED_CLOCK_SKEW))) {
            throw new PositionFromFutureException(recordedAt);
        }
        Position position = new Position(deviceIdentifier, latitude, longitude,
                recordedAt.truncatedTo(ChronoUnit.MICROS), now);
        try {
            // Istnienie urządzenia sprawdza klucz obcy w bazie – bez dodatkowego SELECT-a przy każdej pozycji
            repository.appendToHistory(position);
        } catch (DataIntegrityViolationException e) {
            throw new DeviceNotFoundException(deviceIdentifier);
        }
        repository.updateLastPosition(position);
    }

    @Transactional(readOnly = true)
    public Position lastPosition(String deviceIdentifier) {
        return repository.findLastPosition(deviceIdentifier)
                .orElseThrow(() -> {
                    deviceService.get(deviceIdentifier); // nieznane urządzenie → DeviceNotFoundException
                    return new NoPositionReportedException(deviceIdentifier);
                });
    }
}
