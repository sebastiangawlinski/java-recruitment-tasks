package pl.recruitment.devicetracker.position.api;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.assertj.MvcTestResult;
import pl.recruitment.devicetracker.IntegrationTest;

import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

/**
 * Zapis pozycji jest asynchroniczny (API → Kafka → konsument → baza),
 * więc testy czekają na efekt w bazie przez Awaitility zamiast sprawdzać go od razu.
 */
class PositionApiTest extends IntegrationTest {

    private static final Duration PROCESSING_TIMEOUT = Duration.ofSeconds(10);

    /**
     * Każdy test ma własne urządzenie – wiadomości z poprzedniego testu, które konsument
     * przetworzy z opóźnieniem, nie wpłyną na wynik kolejnego.
     */
    private final String device = "phone-" + UUID.randomUUID().toString().substring(0, 8);

    @BeforeEach
    void registerDevice() {
        mvc.post().uri("/api/devices")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"identifier": "%s", "name": "Telefon", "type": "PHONE"}
                        """.formatted(device))
                .exchange();
    }

    private MvcTestResult report(String device, String json) {
        return mvc.post().uri("/api/devices/{id}/positions", device)
                .contentType(MediaType.APPLICATION_JSON)
                .content(json)
                .exchange();
    }

    private MvcTestResult report(double latitude, double longitude, Instant recordedAt) {
        return report(device, """
                {"latitude": %s, "longitude": %s, "recordedAt": "%s"}
                """.formatted(latitude, longitude, recordedAt));
    }

    private MvcTestResult latest(String device) {
        return mvc.get().uri("/api/devices/{id}/positions/latest", device).exchange();
    }

    /** Czeka, aż konsument zapisze w historii urządzenia podaną liczbę pozycji. */
    private void awaitStoredPositions(int expected) {
        await().atMost(PROCESSING_TIMEOUT).untilAsserted(() ->
                assertThat(jdbc.queryForObject(
                        "SELECT count(*) FROM device_positions WHERE device_identifier = ?", Integer.class, device))
                        .isEqualTo(expected));
    }

    private static Instant minutesAgo(int minutes) {
        return Instant.now().minus(minutes, ChronoUnit.MINUTES).truncatedTo(ChronoUnit.SECONDS);
    }

    @Nested
    @DisplayName("POST /api/devices/{identifier}/positions")
    class Report {

        @Test
        @DisplayName("przyjmuje pozycję: 202, a po przetworzeniu pozycja staje się ostatnią")
        void acceptsPosition() {
            Instant recordedAt = minutesAgo(1);

            assertThat(report(52.2297, 21.0122, recordedAt)).hasStatus(HttpStatus.ACCEPTED);
            awaitStoredPositions(1);

            MvcTestResult result = latest(device);
            assertThat(result).hasStatusOk();
            assertThat(result).bodyJson().extractingPath("$.latitude").isEqualTo(52.2297);
            assertThat(result).bodyJson().extractingPath("$.longitude").isEqualTo(21.0122);
            assertThat(result).bodyJson().extractingPath("$.recordedAt").isEqualTo(recordedAt.toString());
        }

        @Test
        @DisplayName("ponownie wysłana ta sama pozycja zapisuje się tylko raz")
        void storesRepeatedPositionOnce() {
            Instant recordedAt = minutesAgo(2);
            report(52.0, 21.0, recordedAt);
            assertThat(report(52.0, 21.0, recordedAt)).hasStatus(HttpStatus.ACCEPTED);

            // Kolejna, inna pozycja: wiadomości jednego urządzenia są przetwarzane po kolei,
            // więc gdy ona jest zapisana, powtórka też została już obsłużona
            report(52.1, 21.1, minutesAgo(1));

            awaitStoredPositions(2);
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
            assertThat(report(device, """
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
            awaitStoredPositions(2);

            assertThat(latest(device)).bodyJson().extractingPath("$.latitude").isEqualTo(50.0);
        }

        @Test
        @DisplayName("zwraca 404, gdy urządzenie nie wysłało jeszcze pozycji")
        void returnsNotFoundWithoutPositions() {
            assertThat(latest(device)).hasStatus(HttpStatus.NOT_FOUND)
                    .bodyJson().extractingPath("$.detail")
                    .isEqualTo("Device '%s' has not reported any position yet".formatted(device));
        }

        @Test
        @DisplayName("zwraca 404 dla niezarejestrowanego urządzenia")
        void returnsNotFoundForUnknownDevice() {
            assertThat(latest("unknown")).hasStatus(HttpStatus.NOT_FOUND)
                    .bodyJson().extractingPath("$.detail").isEqualTo("Device 'unknown' is not registered");
        }
    }
}
