-- LogiChain : schéma de base (PostgreSQL)
-- Propriétaire du fichier : partie C. Chaque partie ajoute ses tables dans sa section.

-- ===================== PARTIE C : acteurs et rôles =====================
CREATE TABLE role (
    id      BIGSERIAL PRIMARY KEY,
    code    VARCHAR(30) UNIQUE NOT NULL   -- FOURNISSEUR, TRANSPORTEUR, ENTREPOT, CLIENT, GESTIONNAIRE, ADMIN
);

CREATE TABLE acteur (
    id            BIGSERIAL PRIMARY KEY,
    nom           VARCHAR(120) NOT NULL,
    email         VARCHAR(150) UNIQUE NOT NULL,
    mot_de_passe  VARCHAR(255) NOT NULL,
    organisation  VARCHAR(120)
);

CREATE TABLE acteur_role (
    acteur_id BIGINT NOT NULL REFERENCES acteur(id),
    role_id   BIGINT NOT NULL REFERENCES role(id),
    PRIMARY KEY (acteur_id, role_id)
);

-- ===================== PARTIE A : lots et parcours =====================
CREATE TABLE produit (
    id          BIGSERIAL PRIMARY KEY,
    reference   VARCHAR(50)  UNIQUE NOT NULL,
    nom         VARCHAR(150) NOT NULL,
    description TEXT
);

CREATE TABLE lot (
    id               BIGSERIAL PRIMARY KEY,
    numero           VARCHAR(50) UNIQUE NOT NULL,
    produit_id       BIGINT NOT NULL REFERENCES produit(id),
    quantite         INT    NOT NULL CHECK (quantite > 0),
    date_fabrication DATE   NOT NULL,
    etat_courant     VARCHAR(20) NOT NULL DEFAULT 'FABRIQUE',
    version          BIGINT NOT NULL DEFAULT 0     -- @Version (verrou optimiste)
);

CREATE TABLE evenement_trace (
    id                BIGSERIAL PRIMARY KEY,
    lot_id            BIGINT NOT NULL REFERENCES lot(id),
    ancien_etat       VARCHAR(20),
    nouvel_etat       VARCHAR(20) NOT NULL,
    acteur_id         BIGINT NOT NULL REFERENCES acteur(id),
    date_evenement    TIMESTAMP NOT NULL DEFAULT now(),
    evenement_corrige BIGINT REFERENCES evenement_trace(id),  -- correction = nouvel événement
    details           JSONB
);

CREATE INDEX idx_evenement_lot ON evenement_trace(lot_id, date_evenement);

-- Historique immuable : interdit UPDATE et DELETE
CREATE OR REPLACE FUNCTION interdire_modif_trace() RETURNS trigger AS $$
BEGIN
    RAISE EXCEPTION 'evenement_trace est immuable (insert-only)';
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_trace_immuable
    BEFORE UPDATE OR DELETE ON evenement_trace
    FOR EACH ROW EXECUTE FUNCTION interdire_modif_trace();

-- ===================== PARTIE B : généalogie, incident, rappel =====================
-- À compléter par la partie B : composition_lot, incident, livraison (+ index)
-- ==========================================================
-- PARTIE B : Généalogie (Composition), Incidents et Livraisons
-- ==========================================================

CREATE TABLE IF NOT EXISTS composition_lot (
                                               lot_parent_id    BIGINT         NOT NULL,
                                               lot_composant_id BIGINT         NOT NULL,
                                               quantite         NUMERIC(12, 2) NOT NULL CHECK (quantite > 0),
    PRIMARY KEY (lot_parent_id, lot_composant_id),
    CONSTRAINT fk_comp_parent    FOREIGN KEY (lot_parent_id)    REFERENCES lot(id) ON DELETE CASCADE,
    CONSTRAINT fk_comp_composant FOREIGN KEY (lot_composant_id) REFERENCES lot(id) ON DELETE RESTRICT,
    CONSTRAINT chk_comp_no_self  CHECK (lot_parent_id <> lot_composant_id)
    );

CREATE INDEX IF NOT EXISTS idx_composition_composant ON composition_lot(lot_composant_id);

CREATE TABLE IF NOT EXISTS incident (
                                        id               BIGSERIAL      PRIMARY KEY,
                                        lot_id           BIGINT         NOT NULL,
                                        declarant_id     BIGINT         NOT NULL,
                                        motif            TEXT           NOT NULL,
                                        gravite          VARCHAR(20)    NOT NULL DEFAULT 'MAJEURE',
    statut           VARCHAR(20)    NOT NULL DEFAULT 'OUVERT' CHECK (statut IN ('OUVERT', 'CLOS')),
    date_declaration TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_incident_lot       FOREIGN KEY (lot_id)       REFERENCES lot(id),
    CONSTRAINT fk_incident_declarant FOREIGN KEY (declarant_id) REFERENCES acteur(id)
    );

CREATE INDEX IF NOT EXISTS idx_incident_lot ON incident(lot_id);

CREATE TABLE IF NOT EXISTS livraison (
                                         id             BIGSERIAL      PRIMARY KEY,
                                         lot_id         BIGINT         NOT NULL,
                                         client_id      BIGINT         NOT NULL,
                                         quantite       NUMERIC(12, 2) NOT NULL CHECK (quantite > 0),
    date_livraison DATE           NOT NULL DEFAULT CURRENT_DATE,
    reference_bl   VARCHAR(100),
    CONSTRAINT fk_livraison_lot    FOREIGN KEY (lot_id)    REFERENCES lot(id),
    CONSTRAINT fk_livraison_client FOREIGN KEY (client_id) REFERENCES acteur(id)
    );

CREATE INDEX IF NOT EXISTS idx_livraison_lot    ON livraison(lot_id);
CREATE INDEX IF NOT EXISTS idx_livraison_client ON livraison(client_id);