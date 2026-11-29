package pl.recruitment.devicetracker.device.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import pl.recruitment.devicetracker.device.DeviceType;

/**
 * @param identifier unikalny identyfikator nadany przez urządzenie (trafia do URL, więc tylko bezpieczne znaki)
 */
public record RegisterDeviceRequest(
        @NotBlank
        @Size(max = 64)
        @Pattern(regexp = "[A-Za-z0-9._:-]+", message = "may contain only letters, digits and . _ : -")
        String identifier,

        @NotBlank
        @Size(max = 100)
        String name,

        @NotNull
        DeviceType type
) {
}
