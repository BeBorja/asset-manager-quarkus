-- Migrazione V1.0.3: Aggiunta colonne per integrazione Kogito/BPMN
ALTER TABLE assets
ADD COLUMN stato VARCHAR(50) DEFAULT 'PENDING',
ADD COLUMN process_instance_id VARCHAR(255),
ADD COLUMN note TEXT;

-- Opzionale: Indice per velocizzare la ricerca tramite ID processo
CREATE INDEX idx_process_instance ON assets(process_instance_id);