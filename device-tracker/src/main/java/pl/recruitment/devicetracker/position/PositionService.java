package pl.recruitment.devicetracker.position;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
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
    private final KafkaTemplate<String, PositionReported> kafkaTemplate;
    private final Clock clock;

    PositionService(PositionRepository repository,
                    DeviceService deviceService,
                    KafkaTemplate<String, PositionReported> kafkaTemplate,
                    Clock clock) {
        this.repository = repository;
        this.deviceService = deviceService;
        this.kafkaTemplate = kafkaTemplate;
        this.clock = clock;
    }

    /**
     * Przyjmuje pozycję od urządzenia: waliduje ją i publikuje na Kafkę.
     * Zapis do bazy wykonuje później konsument ({@link #save}).
     */
    public void report(String deviceIdentifier, double latitude, double longitude, Instant recordedAt) {
        Instant now = clock.instant().truncatedTo(ChronoUnit.MICROS);
        if (recordedAt.isAfter(now.plus(ALLOWED_CLOCK_SKEW))) {
            throw new PositionFromFutureException(recordedAt);
        }
        // Nieznane urządzenie → DeviceNotFoundException (404) od razu, zanim cokolwiek trafi do kolejki
        deviceService.get(deviceIdentifier);

        PositionReported event = new PositionReported(deviceIdentifier, latitude, longitude,
                recordedAt.truncatedTo(ChronoUnit.MICROS), now);
        // Kluczem jest identyfikator urządzenia: pozycje jednego urządzenia trafiają do tej samej partycji.
        // join() czeka na potwierdzenie z Kafki (acks=all), więc 202 oznacza, że pozycja jest bezpiecznie zapisana.
        kafkaTemplate.send(PositionTopicConfig.TOPIC, deviceIdentifier, event).join();
    }

    /** Zapisuje pozycję w historii i – jeśli jest najnowsza – jako ostatnią pozycję urządzenia. */
    @Transactional
    public void save(PositionReported event) {
        Position position = new Position(event.deviceIdentifier(), event.latitude(), event.longitude(),
                event.recordedAt(), event.receivedAt());
        repository.appendToHistory(position);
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
