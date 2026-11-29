package pl.recruitment.devicetracker.device;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
public class DeviceService {

    private static final Sort BY_REGISTRATION = Sort.by("registeredAt", "identifier");

    private final DeviceRepository repository;
    private final Clock clock;

    DeviceService(DeviceRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    @Transactional
    public Device register(String identifier, String name, DeviceType type) {
        // PostgreSQL przechowuje czas z dokładnością do mikrosekund – ucinamy od razu,
        // żeby odpowiedź na POST i późniejszy GET zwracały tę samą wartość
        Instant now = clock.instant().truncatedTo(ChronoUnit.MICROS);
        Device device = Device.register(identifier, name, type, now);
        try {
            // Unikalność pilnuje klucz główny w bazie – także przy dwóch równoczesnych rejestracjach
            return repository.saveAndFlush(device);
        } catch (DataIntegrityViolationException e) {
            throw new DeviceAlreadyRegisteredException(identifier);
        }
    }

    @Transactional(readOnly = true)
    public Device get(String identifier) {
        return repository.findById(identifier)
                .orElseThrow(() -> new DeviceNotFoundException(identifier));
    }

    @Transactional(readOnly = true)
    public Slice<Device> list(int page, int size) {
        return repository.findAllBy(PageRequest.of(page, size, BY_REGISTRATION));
    }
}
