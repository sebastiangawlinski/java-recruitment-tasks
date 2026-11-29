package pl.recruitment.devicetracker.position;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.OffsetDateTime;
import java.util.Optional;

/**
 * Zapis i odczyt pozycji czystym SQL-em (JdbcClient), bez JPA.
 * Pozycje to strumień prostych rekordów tylko do dopisywania, a zapis korzysta z
 * {@code INSERT ... ON CONFLICT} PostgreSQL – tu pełna kontrola nad zapytaniem jest ważniejsza niż ORM.
 */
@Repository
class PositionRepository {

    private final JdbcClient jdbc;

    PositionRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    /** Dopisuje pozycję do historii; ta sama pozycja wysłana ponownie jest ignorowana. */
    void appendToHistory(Position position) {
        jdbc.sql("""
                        INSERT INTO device_positions (device_identifier, recorded_at, latitude, longitude, received_at)
                        VALUES (:device, :recordedAt, :latitude, :longitude, :receivedAt)
                        ON CONFLICT (device_identifier, recorded_at) DO NOTHING
                        """)
                .paramSource(params(position))
                .update();
    }

    /**
     * Ustawia ostatnią pozycję urządzenia – ale tylko jeśli jest nowsza od zapisanej.
     * Pozycje mogą przychodzić w innej kolejności, niż zostały zmierzone.
     */
    void updateLastPosition(Position position) {
        jdbc.sql("""
                        INSERT INTO device_last_positions (device_identifier, recorded_at, latitude, longitude, received_at)
                        VALUES (:device, :recordedAt, :latitude, :longitude, :receivedAt)
                        ON CONFLICT (device_identifier) DO UPDATE
                            SET recorded_at = EXCLUDED.recorded_at,
                                latitude    = EXCLUDED.latitude,
                                longitude   = EXCLUDED.longitude,
                                received_at = EXCLUDED.received_at
                            WHERE device_last_positions.recorded_at < EXCLUDED.recorded_at
                        """)
                .paramSource(params(position))
                .update();
    }

    Optional<Position> findLastPosition(String deviceIdentifier) {
        return jdbc.sql("""
                        SELECT device_identifier, recorded_at, latitude, longitude, received_at
                        FROM device_last_positions
                        WHERE device_identifier = :device
                        """)
                .param("device", deviceIdentifier)
                .query(PositionRepository::mapRow)
                .optional();
    }

    private static PositionParams params(Position position) {
        return new PositionParams(
                position.deviceIdentifier(),
                Timestamp.from(position.recordedAt()),
                position.latitude(),
                position.longitude(),
                Timestamp.from(position.receivedAt()));
    }

    private static Position mapRow(ResultSet rs, int rowNum) throws SQLException {
        return new Position(
                rs.getString("device_identifier"),
                rs.getDouble("latitude"),
                rs.getDouble("longitude"),
                rs.getObject("recorded_at", OffsetDateTime.class).toInstant(),
                rs.getObject("received_at", OffsetDateTime.class).toInstant());
    }

    /** Nazwy pól = nazwy parametrów {@code :device}, {@code :recordedAt} itd. w SQL. */
    private record PositionParams(String device, Timestamp recordedAt, double latitude, double longitude,
                                  Timestamp receivedAt) {
    }
}
