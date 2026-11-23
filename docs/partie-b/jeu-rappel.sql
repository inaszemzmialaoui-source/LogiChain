DELETE FROM livraison       WHERE lot_id BETWEEN 9001 AND 9006;
DELETE FROM incident        WHERE lot_id BETWEEN 9001 AND 9006;
DELETE FROM composition_lot WHERE lot_parent_id BETWEEN 9001 AND 9006 OR lot_composant_id BETWEEN 9001 AND 9006;
DELETE FROM lot             WHERE id BETWEEN 9001 AND 9006;
DELETE FROM produit         WHERE id IN (9001, 9002);
DELETE FROM acteur          WHERE id BETWEEN 9001 AND 9004;

INSERT INTO acteur (id, nom, email, mot_de_passe) VALUES
                                                      (9001, 'Responsable Qualité B', 'qualite.b@logichain.local', 'hash_test'),
                                                      (9002, 'Pharma Atlas', 'contact@pharma-atlas.ma', 'hash_test'),
                                                      (9003, 'Distrib Nord', 'commandes@distrib-nord.ma', 'hash_test'),
                                                      (9004, 'Clinique Sud', 'achats@clinique-sud.ma', 'hash_test');

INSERT INTO produit (id, reference, nom) VALUES
                                             (9001, 'PRD-MP-01', 'Principe Actif Brut'),
                                             (9002, 'PRD-PF-01', 'Boîte Comprimés 500mg');

INSERT INTO lot (id, numero_lot, produit_id, quantite, date_fabrication, etat_courant) VALUES
                                                                                           (9001, 'LOT-MP-001', 9001, 1000, '2026-10-01', 'TRANSFORME'),
                                                                                           (9002, 'LOT-INT-100', 9002, 500, '2026-10-05', 'TRANSFORME'),
                                                                                           (9003, 'LOT-PF-101', 9002, 300, '2026-10-10', 'LIVRE'),
                                                                                           (9004, 'LOT-INT-200', 9002, 400, '2026-10-06', 'TRANSFORME'),
                                                                                           (9005, 'LOT-PF-201', 9002, 250, '2026-10-12', 'LIVRE'),
                                                                                           (9006, 'LOT-PF-300', 9002, 200, '2026-10-15', 'LIVRE');

INSERT INTO composition_lot (lot_parent_id, lot_composant_id, quantite_utilisee) VALUES
                                                                                     (9002, 9001, 400), (9003, 9002, 300), (9004, 9001, 350), (9005, 9004, 250);

INSERT INTO livraison (id, lot_id, client_id, quantite, date_livraison) VALUES
                                                                            (9001, 9003, 9002, 300, '2026-10-15'),
                                                                            (9002, 9005, 9003, 250, '2026-10-16'),
                                                                            (9003, 9006, 9004, 200, '2026-10-17');