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
