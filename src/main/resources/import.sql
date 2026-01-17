-- This file allow to write SQL commands that will be emitted in test and dev.
-- The commands are commented as their support depends of the database
-- insert into myentity (id, field) values(1, 'field-1');
-- insert into myentity (id, field) values(2, 'field-2');
-- insert into myentity (id, field) values(3, 'field-3');
-- alter sequence myentity_seq restart with 4;

-- Inserimento Utenti (Password in chiaro per semplicità in DEV)
INSERT INTO users (id, username, password) VALUES (1, 'admin', 'admin');
INSERT INTO users (id, username, password) VALUES (2, 'user', 'user');
--
---- Assegnazione Ruoli
INSERT INTO user_roles (user_id, role) VALUES (1, 'ADMIN');
INSERT INTO user_roles (user_id, role) VALUES (2, 'USER');

-- Opzionale: un asset di test per vedere subito qualcosa nella GET
INSERT INTO assets (nome, marca, tipo, serialNumber, valore, data_creazione, data_aggiornamento)
VALUES ('MacBook Pro', 'Apple', 'Laptop', 'SN12345', 2500.0, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);