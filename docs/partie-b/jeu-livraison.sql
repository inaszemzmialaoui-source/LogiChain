-- Nettoyage (le script peut être rejoué)
DELETE FROM livraison   WHERE lot_id IN (9007, 9008);
DELETE FROM lot         WHERE id IN (9007, 9008);
DELETE FROM acteur_role WHERE acteur_id BETWEEN 9101 AND 9103;

-- Rôle client (créé seulement s'il n'existe pas déjà, quelle que soit la casse)
INSERT INTO role (nom)
SELECT 'CLIENT' WHERE NOT EXISTS (SELECT 1 FROM role WHERE UPPER(nom) = 'CLIENT');

INSERT INTO acteur_role (acteur_id, role_id)
SELECT a.id, r.id FROM acteur a, role r
WHERE a.id BETWEEN 9101 AND 9103 AND UPPER(r.nom) = 'CLIENT';

-- Deux lots livrables : l'un intact, l'autre déjà livré en partie
INSERT INTO lot (id, numero_lot, produit_id, quantite, etat_courant) OVERRIDING SYSTEM VALUE VALUES
                                                                                                 (9007, 'LOT-PF-400', 9001, 500, 'EN_STOCK'),
                                                                                                 (9008, 'LOT-PF-401', 9001, 300, 'EN_STOCK');

INSERT INTO livraison (lot_id, client_id, quantite, date_livraison) VALUES (9008, 9101, 100, now());

-- Attention : si vous rejouez jeu-rappel.sql plus tard, supprimez d’abord les liens de rôle, sinon sa suppression des acteurs échoue :

-- DELETE FROM acteur_role WHERE acteur_id BETWEEN 9101 AND 9103;

-- a jouer apres 1
