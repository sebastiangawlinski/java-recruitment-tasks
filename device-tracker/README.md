# Zadanie 2 – device-tracker

Serwis backendowy do rejestracji urządzeń mobilnych oraz zbierania i przechowywania ich pozycji GPS.

*(w przygotowaniu – gotowe urządzenia i pozycje GPS; kolejka Kafka w kolejnym kroku)*

## Wymagania

- Docker – do uruchomienia serwisu i do testów integracyjnych (Testcontainers)
- JDK 21+ – tylko do budowania i testów poza Dockerem (Maven nie jest potrzebny – jest Maven Wrapper)

## Uruchomienie

```bash
docker compose up --build
```

- Swagger UI: http://localhost:8080/swagger-ui.html
- Health: http://localhost:8080/actuator/health

## API

| Metoda | Ścieżka | Opis |
|---|---|---|
| `POST` | `/api/devices` | Rejestracja urządzenia → `201` + `Location`; zajęty identyfikator → `409` |
| `GET` | `/api/devices?page=0&size=20` | Lista urządzeń stronami (`size` ≤ 100), w kolejności rejestracji |
| `GET` | `/api/devices/{identifier}` | Szczegóły urządzenia; nieznane → `404` |
| `POST` | `/api/devices/{identifier}/positions` | Wysłanie pozycji GPS → `202`; nieznane urządzenie → `404` |
| `GET` | `/api/devices/{identifier}/positions/latest` | Ostatnia pozycja urządzenia; brak pozycji lub urządzenia → `404` |

Przykład:

```bash
curl -X POST http://localhost:8080/api/devices \
  -H "Content-Type: application/json" \
  -d '{"identifier": "phone-001", "name": "Telefon testowy", "type": "PHONE"}'

curl -X POST http://localhost:8080/api/devices/phone-001/positions \
  -H "Content-Type: application/json" \
  -d '{"latitude": 52.2297, "longitude": 21.0122, "recordedAt": "2026-11-29T17:00:00Z"}'

curl http://localhost:8080/api/devices/phone-001/positions/latest
```

Typy urządzeń: `PHONE`, `TABLET`, `WEARABLE`, `VEHICLE`, `OTHER`.
Błędy zwracane są w formacie Problem Details (RFC 9457); błędy walidacji zawierają pole `errors` z listą niepoprawnych pól.

## Testy

```bash
./mvnw verify        # Linux / macOS
mvnw.cmd verify      # Windows
```

## Stos

- Java 21, Spring Boot 4 (wirtualne wątki)
- PostgreSQL + Flyway (wersjonowany schemat)
- Testcontainers – testy integracyjne na prawdziwym PostgreSQL
- springdoc-openapi – dokumentacja API i Swagger UI

## Decyzje

- **Identyfikator nadaje urządzenie** (np. numer seryjny) i jest kluczem głównym. Urządzenie zna go od początku, więc może od razu wysyłać pozycje. Unikalności pilnuje baza – także przy dwóch równoczesnych rejestracjach.
- **Typ urządzenia jako enum** – zamknięta lista wartości, walidowana na wejściu.
- **Stronicowanie bez liczenia wszystkich rekordów** (`hasNext` zamiast `totalElements`) – przy bardzo dużej liczbie urządzeń `COUNT(*)` przy każdym zapytaniu byłby kosztowny.
- **Pakiety według funkcji** (`device/`, `position/`), a w nich osobno warstwa HTTP (`api/`) – model bazy nie wycieka do JSON-a.
- **Dwie tabele pozycji**: pełna historia (tylko dopisywanie) i osobno ostatnia pozycja (jeden wiersz na urządzenie, upsert). Odczyt bieżącej pozycji nie przeszukuje historii.
- **„Ostatnia” = najnowszy czas pomiaru, a nie ostatnio odebrana** – urządzenia na słabym zasięgu wysyłają zaległe pozycje z opóźnieniem. Pilnuje tego warunek w `INSERT ... ON CONFLICT DO UPDATE ... WHERE`.
- **Idempotentny zapis pozycji** – kluczem historii jest (urządzenie, czas pomiaru), więc ponowione wysłanie tej samej pozycji (retry po zerwanym połączeniu) nie tworzy duplikatu.
- **Istnienia urządzenia pilnuje klucz obcy**, a nie osobne zapytanie – jeden zapis mniej przy każdej pozycji.
- **Pozycje przez JDBC (`JdbcClient`), urządzenia przez JPA** – pozycje to prosty strumień rekordów zapisywany SQL-em specyficznym dla PostgreSQL; urządzenia to klasyczne CRUD.
- **`202 Accepted` przy wysłaniu pozycji** – kontrakt od początku zakłada przetwarzanie asynchroniczne, więc dodanie kolejki nie zmieni API dla urządzeń.
- **Czas z przyszłości odrzucany z tolerancją 5 minut** – zegary urządzeń bywają lekko przestawione.
