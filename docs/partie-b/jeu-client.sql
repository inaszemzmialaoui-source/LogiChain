DELETE FROM incident WHERE lot_id = 9001;
INSERT INTO incident (lot_id, declarant_id, description, statut) VALUES
    (9001, 9001, 'Corps étranger détecté (jeu de démonstration)', 'OUVERT');