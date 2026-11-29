package pl.recruitment.devicetracker;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class DeviceTrackerApplicationTests extends IntegrationTest {

    @Test
    @DisplayName("Aplikacja startuje z bazą, a health zwraca UP")
    void applicationStartsAndReportsHealthy() {
        assertThat(mvc.get().uri("/actuator/health"))
                .hasStatusOk()
                .bodyJson()
                .extractingPath("$.status").isEqualTo("UP");
    }
}
