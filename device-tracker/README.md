# Zadanie 2 – device-tracker

Serwis backendowy do rejestracji urządzeń mobilnych oraz zbierania i przechowywania ich pozycji GPS.

*(w przygotowaniu – gotowa rejestracja urządzeń; pozycje GPS w kolejnym kroku)*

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

Przykład:

```bash
curl -X POST http://localhost:8080/api/devices \
  -H "Content-Type: application/json" \
  -d '{"identifier": "phone-001", "name": "Telefon testowy", "type": "PHONE"}'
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
- **Pakiety według funkcji** (`device/`), a w nich osobno warstwa HTTP (`device/api/`) – encja nie wycieka do JSON-a.
