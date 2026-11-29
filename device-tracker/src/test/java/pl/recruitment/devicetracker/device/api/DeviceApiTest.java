package pl.recruitment.devicetracker.device.api;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.assertj.MvcTestResult;
import pl.recruitment.devicetracker.IntegrationTest;

import static org.assertj.core.api.Assertions.assertThat;

class DeviceApiTest extends IntegrationTest {

    private MvcTestResult register(String json) {
        return mvc.post().uri("/api/devices")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json)
                .exchange();
    }

    private MvcTestResult register(String identifier, String name, String type) {
        return register("""
                {"identifier": "%s", "name": "%s", "type": "%s"}
                """.formatted(identifier, name, type));
    }

    @Nested
    @DisplayName("POST /api/devices")
    class Register {

        @Test
        @DisplayName("rejestruje urządzenie: 201, nagłówek Location i dane w odpowiedzi")
        void registersDevice() {
            MvcTestResult result = register("phone-001", "Telefon Ani", "PHONE");

            assertThat(result).hasStatus(HttpStatus.CREATED)
                    .hasHeader("Location", "http://localhost/api/devices/phone-001");
            assertThat(result).bodyJson().extractingPath("$.identifier").isEqualTo("phone-001");
            assertThat(result).bodyJson().extractingPath("$.name").isEqualTo("Telefon Ani");
            assertThat(result).bodyJson().extractingPath("$.type").isEqualTo("PHONE");
            assertThat(result).bodyJson().extractingPath("$.registeredAt").isNotNull();
        }

        @Test
        @DisplayName("odrzuca zajęty identyfikator: 409")
        void rejectsDuplicateIdentifier() {
            register("phone-001", "Telefon Ani", "PHONE");

            MvcTestResult result = register("phone-001", "Inny telefon", "PHONE");

            assertThat(result).hasStatus(HttpStatus.CONFLICT)
                    .bodyJson().extractingPath("$.detail").isEqualTo("Device 'phone-001' is already registered");
        }

        @Test
        @DisplayName("odrzuca niepoprawne pola: 400 z listą błędów")
        void rejectsInvalidFields() {
            MvcTestResult result = register("ma spacje", "", "PHONE");

            assertThat(result).hasStatus(HttpStatus.BAD_REQUEST);
            assertThat(result).bodyJson().extractingPath("$.errors.identifier").isNotNull();
            assertThat(result).bodyJson().extractingPath("$.errors.name").isNotNull();
        }

        @Test
        @DisplayName("odrzuca nieznany typ urządzenia: 400")
        void rejectsUnknownType() {
            assertThat(register("phone-001", "Telefon", "TOSTER")).hasStatus(HttpStatus.BAD_REQUEST);
        }
    }

    @Nested
    @DisplayName("GET /api/devices/{identifier}")
    class GetOne {

        @Test
        @DisplayName("zwraca zarejestrowane urządzenie")
        void returnsDevice() {
            register("car-7", "Auto firmowe", "VEHICLE");

            assertThat(mvc.get().uri("/api/devices/car-7"))
                    .hasStatusOk()
                    .bodyJson().extractingPath("$.type").isEqualTo("VEHICLE");
        }

        @Test
        @DisplayName("zwraca 404 dla nieznanego urządzenia")
        void returnsNotFound() {
            assertThat(mvc.get().uri("/api/devices/unknown"))
                    .hasStatus(HttpStatus.NOT_FOUND)
                    .bodyJson().extractingPath("$.detail").isEqualTo("Device 'unknown' is not registered");
        }
    }

    @Nested
    @DisplayName("GET /api/devices")
    class ListAll {

        @Test
        @DisplayName("zwraca urządzenia stronami w kolejności rejestracji")
        void returnsDevicesInPages() {
            register("dev-1", "Pierwsze", "PHONE");
            register("dev-2", "Drugie", "TABLET");
            register("dev-3", "Trzecie", "WEARABLE");

            MvcTestResult firstPage = mvc.get().uri("/api/devices?page=0&size=2").exchange();
            MvcTestResult lastPage = mvc.get().uri("/api/devices?page=1&size=2").exchange();

            assertThat(firstPage).bodyJson().extractingPath("$.content[*].identifier").asArray()
                    .containsExactly("dev-1", "dev-2");
            assertThat(firstPage).bodyJson().extractingPath("$.hasNext").isEqualTo(true);
            assertThat(lastPage).bodyJson().extractingPath("$.content[*].identifier").asArray()
                    .containsExactly("dev-3");
            assertThat(lastPage).bodyJson().extractingPath("$.hasNext").isEqualTo(false);
        }

        @Test
        @DisplayName("odrzuca zbyt duży rozmiar strony: 400")
        void rejectsTooLargePage() {
            assertThat(mvc.get().uri("/api/devices?size=1000")).hasStatus(HttpStatus.BAD_REQUEST);
        }
    }
}
