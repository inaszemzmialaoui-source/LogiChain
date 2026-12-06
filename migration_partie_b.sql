CREATE TABLE IF NOT EXISTS composition_lot (
    lot_parent_id BIGINT NOT NULL REFERENCES lot(id) ON DELETE CASCADE,
    lot_composant_id BIGINT NOT NULL REFERENCES lot(id) ON DELETE RESTRICT,
    quantite_utilisee NUMERIC(12,2) NOT NULL CHECK (quantite_utilisee > 0),
    PRIMARY KEY (lot_parent_id, lot_composant_id),
    CONSTRAINT chk_comp_no_self CHECK (lot_parent_id <> lot_composant_id)
);

CREATE TABLE IF NOT EXISTS incident (
    id BIGSERIAL PRIMARY KEY,
    lot_id BIGINT NOT NULL REFERENCES lot(id),
    declarant_id BIGINT NOT NULL REFERENCES acteur(id),
    description TEXT NOT NULL,
    statut VARCHAR(20) NOT NULL DEFAULT 'OUVERT' CHECK (statut IN ('OUVERT', 'CLOS')),
    date_creation TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS livraison (
    id BIGSERIAL PRIMARY KEY,
    lot_id BIGINT NOT NULL REFERENCES lot(id),
    client_id BIGINT NOT NULL REFERENCES acteur(id),
    quantite NUMERIC(12,2) NOT NULL CHECK (quantite > 0),
    date_livraison DATE NOT NULL DEFAULT CURRENT_DATE
);

CREATE INDEX IF NOT EXISTS idx_composition_composant ON composition_lot(lot_composant_id);
CREATE INDEX IF NOT EXISTS idx_incident_lot ON incident(lot_id);
CREATE INDEX IF NOT EXISTS idx_livraison_lot ON livraison(lot_id);
CREATE INDEX IF NOT EXISTS idx_livraison_client ON livraison(client_id);

ALTER TABLE acteur ADD COLUMN IF NOT EXISTS actif BOOLEAN DEFAULT TRUE;
ALTER TABLE role ADD COLUMN IF NOT EXISTS nom VARCHAR(150);
