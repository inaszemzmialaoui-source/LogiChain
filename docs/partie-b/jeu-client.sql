-- Nettoyage (le script peut être rejoué)
DELETE FROM incident WHERE lot_id = 9001;

-- Un incident ouvert sur la matière première L1 (LOT-MP-001)
INSERT INTO incident (lot_id, declarant_id, description, statut) VALUES
    (9001, 9001, 'Corps étranger détecté (jeu de démonstration)', 'OUVERT');
-- a jouer apres les 3