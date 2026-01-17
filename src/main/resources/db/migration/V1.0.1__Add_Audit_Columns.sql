-- Aggiunge le colonne senza toccare quelle esistenti

-- Ho diviso l'aggiunta delle colonne in due righe separate
-- perché a volte fare tutto in un'unica istruzione può dare problemi su alcuni database.
-- Così è più facile capire cosa succede se c'è un errore,
-- ed è più sicuro quando si modifica una tabella già usata.
ALTER TABLE assets ADD COLUMN data_creazione TIMESTAMP DEFAULT CURRENT_TIMESTAMP;
ALTER TABLE assets ADD COLUMN data_aggiornamento TIMESTAMP DEFAULT CURRENT_TIMESTAMP;