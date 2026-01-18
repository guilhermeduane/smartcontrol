DROP TABLE IF EXISTS devices;

CREATE TABLE devices (
    id VARCHAR(255) PRIMARY KEY,
    active BOOLEAN NOT NULL,
    last_updated TIMESTAMP
);

INSERT INTO devices (id, active, last_updated) VALUES ('esp32-01', false, NOW());
