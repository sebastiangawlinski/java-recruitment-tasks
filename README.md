# Zadania rekrutacyjne – Java

Dwa niezależne projekty Maven – każdy buduje się i uruchamia osobno, z własnego katalogu.

| Projekt | Zadanie |
|---|---|
| [`trees/`](trees) | Zadanie 1 – model OOP drzew liściastych i iglastych |
| [`device-tracker/`](device-tracker) | Zadanie 2 – serwis rejestracji urządzeń i lokalizacji GPS |

Szczegóły, wymagania i instrukcje uruchomienia są w README każdego projektu.

## CI

GitHub Actions ([`.github/workflows/ci.yml`](.github/workflows/ci.yml)) przy każdym pushu i pull requeście buduje oba projekty i uruchamia ich testy (`./mvnw verify`) na czystej maszynie.
