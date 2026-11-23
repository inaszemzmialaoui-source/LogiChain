DELETE FROM incident        WHERE lot_id BETWEEN 9001 AND 9009 OR declarant_id = 9001;
DELETE FROM livraison       WHERE lot_id BETWEEN 9001 AND 9009;
DELETE FROM composition_lot WHERE lot_parent_id BETWEEN 9001 AND 9009 OR lot_composant_id BETWEEN 9001 AND 9009;
DELETE FROM acteur_role     WHERE acteur_id IN (9001, 9002, 9003, 9004);
DELETE FROM lot             WHERE id BETWEEN 9001 AND 9009;
DELETE FROM produit         WHERE id IN (9001, 9002);
DELETE FROM acteur          WHERE id BETWEEN 9001 AND 9004;
DELETE FROM role            WHERE nom = 'CLIENT';