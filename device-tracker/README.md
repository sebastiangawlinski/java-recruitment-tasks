# Zadanie 2 – device-tracker

Serwis backendowy do rejestracji urządzeń mobilnych oraz zbierania i przechowywania ich pozycji GPS.

*(w przygotowaniu – na razie szkielet aplikacji)*

## Wymagania

- Docker – do uruchomienia serwisu i do testów integracyjnych (Testcontainers)
- JDK 21+ – tylko do budowania i testów poza Dockerem (Maven nie jest potrzebny – jest Maven Wrapper)

## Uruchomienie

```bash
docker compose up --build
```

- Swagger UI: http://localhost:8080/swagger-ui.html
- Health: http://localhost:8080/actuator/health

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
