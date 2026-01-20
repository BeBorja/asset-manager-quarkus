-- Inserimento Utenti di Test
INSERT INTO users (id, username, password) VALUES
(1, 'admin_user', 'admin123'),
(2, 'standard_user', 'user123');

-- Inserimento Ruoli
INSERT INTO user_roles (user_id, role) VALUES
(1, 'ADMIN'),
(1, 'USER'),
(2, 'USER');

-- Questa è la riga che dava errore. In MySQL si scrive così:
ALTER TABLE users AUTO_INCREMENT = 3;