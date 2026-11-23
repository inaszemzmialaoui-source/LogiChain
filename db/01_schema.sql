-- ===================== PARTIE C : acteurs et rôles =====================
CREATE TABLE role (
                      id      BIGSERIAL PRIMARY KEY,
                      code    VARCHAR(30) UNIQUE NOT NULL,
                      nom     VARCHAR(150) -- Ajouté pour satisfaire les tests
);

CREATE TABLE acteur (
                        id            BIGSERIAL PRIMARY KEY,
                        nom           VARCHAR(120) NOT NULL,
                        email         VARCHAR(150) UNIQUE NOT NULL,
                        mot_de_passe  VARCHAR(255), -- Rendu facultatif pour les tests
                        organisation  VARCHAR(120),
                        actif         BOOLEAN DEFAULT TRUE -- Ajouté pour les tests
);

CREATE TABLE acteur_role (
                             acteur_id BIGINT NOT NULL REFERENCES acteur(id) ON DELETE CASCADE,
                             role_id   BIGINT NOT NULL REFERENCES role(id),
                             PRIMARY KEY (acteur_id, role_id)
);

-- ===================== PARTIE A : lots et parcours =====================
CREATE TABLE produit (
                         id          BIGSERIAL PRIMARY KEY,
                         reference   VARCHAR(50), -- Rendu facultatif pour les tests
                         nom         VARCHAR(150) NOT NULL,
                         description TEXT
);

CREATE TABLE lot (
                     id               BIGSERIAL PRIMARY KEY,
                     numero_lot       VARCHAR(50) UNIQUE NOT NULL, -- Renommé pour les tests
                     produit_id       BIGINT NOT NULL REFERENCES produit(id),
                     quantite         INT    NOT NULL CHECK (quantite > 0),
                     date_fabrication DATE   DEFAULT CURRENT_DATE, -- Facultatif pour les tests
                     etat_courant     VARCHAR(20) NOT NULL DEFAULT 'FABRIQUE',
                     version          BIGINT NOT NULL DEFAULT 0
);

CREATE TABLE evenement_trace (
                                 id                BIGSERIAL PRIMARY KEY,
                                 lot_id            BIGINT NOT NULL REFERENCES lot(id),
                                 ancien_etat       VARCHAR(20),
                                 nouvel_etat       VARCHAR(20) NOT NULL,
                                 acteur_id         BIGINT NOT NULL REFERENCES acteur(id),
                                 date_evenement    TIMESTAMP NOT NULL DEFAULT now(),
                                 evenement_corrige BIGINT REFERENCES evenement_trace(id),
                                 details           JSONB
);

-- ===================== PARTIE B : généalogie, incident, rappel =====================
CREATE TABLE composition_lot (
                                 lot_parent_id    BIGINT NOT NULL REFERENCES lot(id),
                                 lot_composant_id BIGINT NOT NULL REFERENCES lot(id),
                                 quantite_utilisee NUMERIC(12, 2) NOT NULL CHECK (quantite_utilisee > 0), -- Renommé
                                 PRIMARY KEY (lot_parent_id, lot_composant_id),
                                 CONSTRAINT chk_comp_no_self CHECK (lot_parent_id <> lot_composant_id)
);

CREATE TABLE incident (
                          id               BIGSERIAL PRIMARY KEY,
                          lot_id           BIGINT NOT NULL REFERENCES lot(id),
                          declarant_id     BIGINT NOT NULL REFERENCES acteur(id),
                          description      TEXT NOT NULL, -- Renommé
                          gravite          VARCHAR(20) NOT NULL DEFAULT 'MAJEURE',
                          statut           VARCHAR(20) NOT NULL DEFAULT 'OUVERT' CHECK (statut IN ('OUVERT', 'CLOS')),
                          date_creation    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP -- Renommé
);

CREATE TABLE livraison (
                           id             BIGSERIAL PRIMARY KEY,
                           lot_id         BIGINT NOT NULL REFERENCES lot(id),
                           client_id      BIGINT NOT NULL REFERENCES acteur(id),
                           quantite       NUMERIC(12, 2) NOT NULL CHECK (quantite > 0),
                           date_livraison DATE NOT NULL DEFAULT CURRENT_DATE,
                           reference_bl   VARCHAR(100)
);

-- Index
CREATE INDEX idx_evenement_lot ON evenement_trace(lot_id, date_evenement);
CREATE INDEX idx_composition_composant ON composition_lot(lot_composant_id);
CREATE INDEX idx_incident_lot ON incident(lot_id);
CREATE INDEX idx_livraison_lot ON livraison(lot_id);
CREATE INDEX idx_livraison_client ON livraison(client_id);