CREATE TABLE devices
(
    -- Identyfikator nadany przez samo urządzenie (np. numer seryjny) – klucz naturalny
    identifier    VARCHAR(64)  NOT NULL PRIMARY KEY,
    name          VARCHAR(100) NOT NULL,
    type          VARCHAR(20)  NOT NULL,
    registered_at TIMESTAMPTZ  NOT NULL
);

-- Lista urządzeń jest stronicowana po dacie rejestracji
CREATE INDEX idx_devices_registered_at ON devices (registered_at, identifier);
