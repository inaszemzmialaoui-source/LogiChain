-- Nettoyage (le script peut être rejoué)
DELETE FROM composition_lot WHERE lot_parent_id = 9009 OR lot_composant_id = 9009;
DELETE FROM lot WHERE id = 9009;

-- Un lot fini sans composition, à composer à l'écran
INSERT INTO lot (id, numero_lot, produit_id, quantite, etat_courant) OVERRIDING SYSTEM VALUE VALUES
    (9009, 'LOT-PF-500', 9001, 250, 'FABRIQUE');

-- Attention : Si vous rejouez jeu-rappel.sql plus tard,
-- jouez d’abord le nettoyage de ce script (ses deux DELETE). Sinon
-- la suppression des lots 9001 à 9006 est bloquée par les compositions qui les référencent.
-- a jouer apres les 2