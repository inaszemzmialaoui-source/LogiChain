-- a jouer premierement !!!!!!!!!
-- Nettoyage idempotent du jeu de test Partie B (IDs 9001 à 9006)
DELETE FROM livraison       WHERE lot_id BETWEEN 9001 AND 9006;
DELETE FROM incident        WHERE lot_id BETWEEN 9001 AND 9006;
DELETE FROM composition_lot WHERE lot_parent_id BETWEEN 9001 AND 9006 OR lot_composant_id BETWEEN 9001 AND 9006;
DELETE FROM lot             WHERE id BETWEEN 9001 AND 9006;
DELETE FROM produit         WHERE id IN (9001, 9002);
DELETE FROM acteur          WHERE id BETWEEN 9001 AND 9004;

-- 1. Acteurs de test (1 déclarant qualité + 3 clients finaux)
INSERT INTO acteur (id, nom, email, mot_de_passe, organisation) VALUES
                                                                    (9001, 'Responsable Qualité B', 'qualite.b@logichain.local', 'hash_test', 'LogiChain Qualité'),
                                                                    (9002, 'Pharma Atlas',          'contact@pharma-atlas.ma',   'hash_test', 'Pharma Atlas'),
                                                                    (9003, 'Distrib Nord',          'commandes@distrib-nord.ma', 'hash_test', 'Distrib Nord'),
                                                                    (9004, 'Clinique Sud',          'achats@clinique-sud.ma',    'hash_test', 'Clinique Sud');-- 2. Produits de test
-- 2. Produits de test
INSERT INTO produit (id, reference, nom, description) VALUES
                                                          (9001, 'PRD-MP-01', 'Principe Actif Brut', 'Matière première pharmaceutique'),
                                                          (9002, 'PRD-PF-01', 'Boîte Comprimés 500mg', 'Produit fini conditionné');
-- 3. Lots de test (9001 = L1 source, 9002..9005 = descendants, 9006 = L6 indépendant)
INSERT INTO lot (id, numero, produit_id, quantite, date_fabrication, etat_courant, version) VALUES
                                                                                                (9001, 'LOT-MP-001', 9001, 1000.00, '2026-10-01', 'TRANSFORME', 0),
                                                                                                (9002, 'LOT-INT-100', 9002, 500.00, '2026-10-05', 'TRANSFORME', 0),
                                                                                                (9003, 'LOT-PF-101',  9002, 300.00, '2026-10-10', 'LIVRE',      0),
                                                                                                (9004, 'LOT-INT-200', 9002, 400.00, '2026-10-06', 'TRANSFORME', 0),
                                                                                                (9005, 'LOT-PF-201',  9002, 250.00, '2026-10-12', 'LIVRE',      0),
                                                                                                (9006, 'LOT-PF-300',  9002, 200.00, '2026-10-15', 'LIVRE',      0);

-- 4. Généalogie (Arbre L1 -> L2 -> L3 et L1 -> L4 -> L5 ; L6 isolé)
INSERT INTO composition_lot (lot_parent_id, lot_composant_id, quantite) VALUES
                                                                            (9002, 9001, 400.00), -- L2 fabrique avec L1
                                                                            (9003, 9002, 300.00), -- L3 fabrique avec L2
                                                                            (9004, 9001, 350.00), -- L4 fabrique avec L1
                                                                            (9005, 9004, 250.00); -- L5 fabrique avec L4

-- 5. Livraisons aux clients
INSERT INTO livraison (id, lot_id, client_id, quantite, date_livraison, reference_bl) VALUES
                                                                                          (9001, 9003, 9002, 300.00, '2026-10-15', 'BL-2026-9001'), -- L3 -> Pharma Atlas
                                                                                          (9002, 9005, 9003, 250.00, '2026-10-16', 'BL-2026-9002'), -- L5 -> Distrib Nord
                                                                                          (9003, 9006, 9004, 200.00, '2026-10-17', 'BL-2026-9003'); -- L6 (non impacte) -> Clinique Sud