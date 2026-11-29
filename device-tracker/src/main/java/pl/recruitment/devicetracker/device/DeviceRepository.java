package pl.recruitment.devicetracker.device;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;

interface DeviceRepository extends JpaRepository<Device, String> {

    /** {@link Slice} zamiast {@code Page} – bez kosztownego {@code COUNT(*)} na dużej tabeli. */
    Slice<Device> findAllBy(Pageable pageable);
}
