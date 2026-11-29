# Zadanie 2 – device-tracker

Serwis backendowy do rejestracji urządzeń mobilnych oraz zbierania i przechowywania ich pozycji GPS.

## Wymagania

- Docker – do uruchomienia serwisu i do testów integracyjnych (Testcontainers)
- JDK 21+ – tylko do budowania i testów poza Dockerem (Maven nie jest potrzebny – jest Maven Wrapper)

## Uruchomienie

```bash
docker compose up --build
```

Uruchamia aplikację, PostgreSQL i Kafkę.

- Swagger UI: http://localhost:8080/swagger-ui.html
- Health: http://localhost:8080/actuator/health
- Kafka z poziomu hosta (np. narzędzia): `localhost:9094`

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

Pozycja jest zapisywana asynchronicznie (przez Kafkę), więc `positions/latest` pokazuje ją po chwili – zwykle po kilku milisekundach od odpowiedzi `202`.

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
- Apache Kafka (tryb KRaft) – kolejka pozycji między API a bazą
- Testcontainers – testy integracyjne na prawdziwym PostgreSQL i Kafce; Awaitility do sprawdzania efektów asynchronicznych
- springdoc-openapi – dokumentacja API i Swagger UI

## Decyzje

- **Identyfikator nadaje urządzenie** (np. numer seryjny) i jest kluczem głównym. Urządzenie zna go od początku, więc może od razu wysyłać pozycje. Unikalności pilnuje baza – także przy dwóch równoczesnych rejestracjach.
- **Typ urządzenia jako enum** – zamknięta lista wartości, walidowana na wejściu.
- **Stronicowanie bez liczenia wszystkich rekordów** (`hasNext` zamiast `totalElements`) – przy bardzo dużej liczbie urządzeń `COUNT(*)` przy każdym zapytaniu byłby kosztowny.
- **Pakiety według funkcji** (`device/`, `position/`), a w nich osobno warstwa HTTP (`api/`) – model bazy nie wycieka do JSON-a.
- **Dwie tabele pozycji**: pełna historia (tylko dopisywanie) i osobno ostatnia pozycja (jeden wiersz na urządzenie, upsert). Odczyt bieżącej pozycji nie przeszukuje historii.
- **„Ostatnia” = najnowszy czas pomiaru, a nie ostatnio odebrana** – urządzenia na słabym zasięgu wysyłają zaległe pozycje z opóźnieniem. Pilnuje tego warunek w `INSERT ... ON CONFLICT DO UPDATE ... WHERE`.
- **Ta sama pozycja zapisuje się tylko raz** – kluczem historii jest (urządzenie, czas pomiaru), więc ponowione wysłanie tej samej pozycji (retry po zerwanym połączeniu) nie tworzy duplikatu.
- **Pozycje przez JDBC (`JdbcClient`), urządzenia przez JPA** – pozycje to prosty strumień rekordów zapisywany SQL-em specyficznym dla PostgreSQL; urządzenia to klasyczne CRUD.
- **Czas z przyszłości odrzucany z tolerancją 5 minut** – zegary urządzeń bywają lekko przestawione.

### Kafka

```
urządzenie ──POST──► API ──► topik device-positions ──► konsument ──► PostgreSQL
              ◄─ 202 ─┘        (6 partycji, klucz = urządzenie)
```

- **API tylko waliduje i publikuje**, zapis do bazy robi konsument. Szczyty ruchu buforuje Kafka, a nie baza.
- **Kluczem wiadomości jest identyfikator urządzenia** – pozycje jednego urządzenia trafiają do tej samej partycji i są przetwarzane po kolei; różne urządzenia przetwarzają się równolegle.
- **`202` dopiero po potwierdzeniu z Kafki** (`acks=all`, API czeka na wynik wysyłki) – odpowiedź oznacza, że pozycja jest bezpiecznie zapisana w kolejce. Czekanie jest tanie dzięki wirtualnym wątkom.
- **Nieznane urządzenie → `404` od razu** – API sprawdza istnienie urządzenia (odczyt po kluczu głównym), zanim cokolwiek trafi do kolejki. Dzięki temu konsument nie dostaje wiadomości, których nie da się zapisać.
- **Dostarczenie „co najmniej raz”** – ta sama wiadomość może zostać przetworzona ponownie (np. po restarcie); zapis jest na to odporny (patrz wyżej: ta sama pozycja zapisuje się tylko raz).
- **Wiadomości jako czysty JSON** (bez nazw klas Javy w nagłówkach), a wiadomość, której nie da się odczytać, jest pomijana z logiem błędu (`ErrorHandlingDeserializer`) zamiast blokować konsumenta.
- **Koszt: ostateczna spójność** – ostatnia pozycja jest widoczna z opóźnieniem rzędu milisekund.

## Skalowanie

Wymaganie: bardzo duża liczba urządzeń, które jednocześnie wysyłają pozycje. Ruch jest zdominowany przez zapisy pozycji, odczyty są rzadsze.

### Co jest gotowe teraz

- **Aplikacja jest bezstanowa** – można uruchomić wiele instancji za load balancerem; cały stan jest w bazie.
- **Wirtualne wątki** – tysiące równoległych żądań nie wyczerpują puli wątków serwera.
- **Kolejka Kafka między API a bazą** – API odpowiada szybko niezależnie od obciążenia bazy; konsumentów można dołożyć do liczby partycji (6), uruchamiając więcej instancji aplikacji.
- **Tani zapis pozycji** – dwa zapytania w jednej transakcji, wykonywane przez konsumenta.
- **Tani odczyt bieżącej pozycji** – jeden wiersz po kluczu głównym, niezależnie od rozmiaru historii.
- **Odporność na ponowienia i złą kolejność** – wiadomość przetworzona dwa razy albo zaległa pozycja nie psują danych.

### Kolejne kroki (niezaimplementowane)

W kolejności, w jakiej wprowadzałbym je przy rosnącym ruchu:

1. **Zapis wsadowy** – konsument zapisuje pozycje paczkami zamiast pojedynczo; dodatkowo endpoint przyjmujący wiele pozycji naraz (urządzenia zbierają je offline).
2. **Topik błędów (dead letter topic)** – wiadomości, których nie udało się zapisać mimo ponowień, trafiają do osobnego topicu do analizy, zamiast być tylko logowane.
3. **Partycjonowanie historii po czasie** (partycjonowanie deklaratywne PostgreSQL albo TimescaleDB) i polityka retencji – stare dane usuwa się całymi partycjami, indeksy pozostają małe.
4. **Cache urządzeń i ostatnich pozycji (Redis)** – sprawdzenie istnienia urządzenia przy każdej pozycji i odczyty bieżącej pozycji bez obciążania bazy.
5. **Repliki bazy do odczytu, klaster Kafki** – odciążenie głównej bazy; produkcyjnie co najmniej 3 brokery i replikacja topiców.

### Czego świadomie brakuje

- **Uwierzytelnianie urządzeń** – obecnie każdy może wysłać pozycję za dowolne urządzenie. Produkcyjnie: token lub klucz API wydawany przy rejestracji (albo mTLS) i limit żądań na urządzenie.
- **Obserwowalność** – poza `health`: metryki (Prometheus), logi strukturalne, tracing.
- **Odczyt historii pozycji** – dane są zapisywane, ale zadanie nie wymagało endpointu do ich pobierania.
