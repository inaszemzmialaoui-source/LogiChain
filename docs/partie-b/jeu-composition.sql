DELETE FROM composition_lot WHERE lot_parent_id = 9009 OR lot_composant_id = 9009;
DELETE FROM lot WHERE id = 9009;

INSERT INTO lot (id, numero_lot, produit_id, quantite, date_fabrication, etat_courant) VALUES
    (9009, 'LOT-PF-500', 9002, 250, '2026-11-05', 'FABRIQUE');