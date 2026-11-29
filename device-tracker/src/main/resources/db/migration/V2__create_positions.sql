-- Historia pozycji: tylko dopisywanie.
-- Klucz (urządzenie, czas pomiaru) sprawia, że ponownie wysłana ta sama pozycja nie tworzy duplikatu
-- i jednocześnie służy jako indeks do odczytu historii urządzenia.
CREATE TABLE device_positions
(
    device_identifier VARCHAR(64)      NOT NULL REFERENCES devices (identifier),
    recorded_at       TIMESTAMPTZ      NOT NULL,
    latitude          DOUBLE PRECISION NOT NULL,
    longitude         DOUBLE PRECISION NOT NULL,
    received_at       TIMESTAMPTZ      NOT NULL,
    PRIMARY KEY (device_identifier, recorded_at)
);

-- Ostatnia pozycja: jeden wiersz na urządzenie, aktualizowany przy każdej nowszej pozycji.
-- Odczyt „gdzie jest teraz urządzenie” nie musi przeszukiwać całej historii.
CREATE TABLE device_last_positions
(
    device_identifier VARCHAR(64)      NOT NULL PRIMARY KEY REFERENCES devices (identifier),
    recorded_at       TIMESTAMPTZ      NOT NULL,
    latitude          DOUBLE PRECISION NOT NULL,
    longitude         DOUBLE PRECISION NOT NULL,
    received_at       TIMESTAMPTZ      NOT NULL
);
