DELETE FROM livraison   WHERE lot_id IN (9007, 9008);
DELETE FROM lot         WHERE id IN (9007, 9008);

INSERT INTO role (nom) SELECT 'CLIENT' WHERE NOT EXISTS (SELECT 1 FROM role WHERE UPPER(nom) = 'CLIENT');

INSERT INTO acteur_role (acteur_id, role_id)
SELECT a.id, r.id FROM acteur a, role r
WHERE a.id IN (9002, 9003, 9004) AND UPPER(r.nom) = 'CLIENT';

INSERT INTO lot (id, numero_lot, produit_id, quantite, date_fabrication, etat_courant) VALUES
                                                                                           (9007, 'LOT-PF-400', 9002, 500, '2026-11-01', 'EN_STOCK'),
                                                                                           (9008, 'LOT-PF-401', 9002, 300, '2026-11-02', 'EN_STOCK');

INSERT INTO livraison (lot_id, client_id, quantite, date_livraison) VALUES (9008, 9002, 100, now());