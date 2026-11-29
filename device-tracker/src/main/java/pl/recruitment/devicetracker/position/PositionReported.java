package pl.recruitment.devicetracker.position;

import java.time.Instant;

/**
 * Zdarzenie „urządzenie zgłosiło pozycję” – treść wiadomości wysyłanej na topik Kafki
 * {@value PositionTopicConfig#TOPIC} (jako JSON, kluczem jest identyfikator urządzenia).
 * <p>
 * API publikuje je po walidacji żądania, a konsument zapisuje pozycję do bazy.
 *
 * @param recordedAt kiedy urządzenie zmierzyło pozycję (czas z urządzenia)
 * @param receivedAt kiedy API przyjęło pozycję – ustalane przed wysłaniem do Kafki,
 *                   bo zapis do bazy może nastąpić później
 */
public record PositionReported(String deviceIdentifier,
                               double latitude,
                               double longitude,
                               Instant recordedAt,
                               Instant receivedAt) {
}
