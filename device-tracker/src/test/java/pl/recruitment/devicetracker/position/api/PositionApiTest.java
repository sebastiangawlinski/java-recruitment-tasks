package pl.recruitment.devicetracker.position.api;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.assertj.MvcTestResult;
import pl.recruitment.devicetracker.IntegrationTest;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static org.assertj.core.api.Assertions.assertThat;

class PositionApiTest extends IntegrationTest {

    private static final String DEVICE = "phone-001";

    @BeforeEach
    void registerDevice() {
        mvc.post().uri("/api/devices")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"identifier": "%s", "name": "Telefon", "type": "PHONE"}
                        """.formatted(DEVICE))
                .exchange();
    }

    private MvcTestResult report(String device, String json) {
        return mvc.post().uri("/api/devices/{id}/positions", device)
                .contentType(MediaType.APPLICATION_JSON)
                .content(json)
                .exchange();
    }

    private MvcTestResult report(double latitude, double longitude, Instant recordedAt) {
        return report(DEVICE, """
                {"latitude": %s, "longitude": %s, "recordedAt": "%s"}
                """.formatted(latitude, longitude, recordedAt));
    }

    private MvcTestResult latest(String device) {
        return mvc.get().uri("/api/devices/{id}/positions/latest", device).exchange();
    }

    private static Instant minutesAgo(int minutes) {
        return Instant.now().minus(minutes, ChronoUnit.MINUTES).truncatedTo(ChronoUnit.SECONDS);
    }

    @Nested
    @DisplayName("POST /api/devices/{identifier}/positions")
    class Report {

        @Test
        @DisplayName("przyjmuje pozycję: 202, a pozycja staje się ostatnią")
        void acceptsPosition() {
            Instant recordedAt = minutesAgo(1);

            assertThat(report(52.2297, 21.0122, recordedAt)).hasStatus(HttpStatus.ACCEPTED);

            MvcTestResult result = latest(DEVICE);
            assertThat(result).hasStatusOk();
            assertThat(result).bodyJson().extractingPath("$.latitude").isEqualTo(52.2297);
            assertThat(result).bodyJson().extractingPath("$.longitude").isEqualTo(21.0122);
            assertThat(result).bodyJson().extractingPath("$.recordedAt").isEqualTo(recordedAt.toString());
        }

        @Test
        @DisplayName("ponownie wysłana ta sama pozycja nie powoduje błędu")
        void acceptsRepeatedPosition() {
            Instant recordedAt = minutesAgo(1);
            report(52.0, 21.0, recordedAt);

            assertThat(report(52.0, 21.0, recordedAt)).hasStatus(HttpStatus.ACCEPTED);
        }

        @Test
        @DisplayName("zwraca 404 dla niezarejestrowanego urządzenia")
        void rejectsUnknownDevice() {
            MvcTestResult result = report("unknown", """
                    {"latitude": 52.0, "longitude": 21.0, "recordedAt": "%s"}
                    """.formatted(minutesAgo(1)));

            assertThat(result).hasStatus(HttpStatus.NOT_FOUND)
                    .bodyJson().extractingPath("$.detail").isEqualTo("Device 'unknown' is not registered");
        }

        @Test
        @DisplayName("odrzuca współrzędne spoza zakresu: 400 z listą błędów")
        void rejectsOutOfRangeCoordinates() {
            MvcTestResult result = report(91.0, -181.0, minutesAgo(1));

            assertThat(result).hasStatus(HttpStatus.BAD_REQUEST);
            assertThat(result).bodyJson().extractingPath("$.errors.latitude").isNotNull();
            assertThat(result).bodyJson().extractingPath("$.errors.longitude").isNotNull();
        }

        @Test
        @DisplayName("odrzuca brak czasu pomiaru: 400")
        void rejectsMissingTimestamp() {
            assertThat(report(DEVICE, """
                    {"latitude": 52.0, "longitude": 21.0}
                    """)).hasStatus(HttpStatus.BAD_REQUEST);
        }

        @Test
        @DisplayName("odrzuca pozycję z przyszłości: 400")
        void rejectsFutureTimestamp() {
            Instant inOneHour = Instant.now().plus(1, ChronoUnit.HOURS);

            assertThat(report(52.0, 21.0, inOneHour)).hasStatus(HttpStatus.BAD_REQUEST);
        }
    }

    @Nested
    @DisplayName("GET /api/devices/{identifier}/positions/latest")
    class Latest {

        @Test
        @DisplayName("zwraca najnowszą pozycję, nawet gdy starsza przyszła później")
        void returnsNewestByRecordedTime() {
            report(50.0, 20.0, minutesAgo(1));   // nowsza
            report(10.0, 10.0, minutesAgo(30));  // starsza, ale dotarła później

            assertThat(latest(DEVICE)).bodyJson().extractingPath("$.latitude").isEqualTo(50.0);
        }

        @Test
        @DisplayName("zwraca 404, gdy urządzenie nie wysłało jeszcze pozycji")
        void returnsNotFoundWithoutPositions() {
            assertThat(latest(DEVICE)).hasStatus(HttpStatus.NOT_FOUND)
                    .bodyJson().extractingPath("$.detail")
                    .isEqualTo("Device 'phone-001' has not reported any position yet");
        }

        @Test
        @DisplayName("zwraca 404 dla niezarejestrowanego urządzenia")
        void returnsNotFoundForUnknownDevice() {
            assertThat(latest("unknown")).hasStatus(HttpStatus.NOT_FOUND)
                    .bodyJson().extractingPath("$.detail").isEqualTo("Device 'unknown' is not registered");
        }
    }
}
