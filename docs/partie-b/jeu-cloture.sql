DELETE FROM incident WHERE lot_id IN (9001, 9006);
INSERT INTO incident (lot_id, declarant_id, description, statut) VALUES
                                                                     (9001, 9001, 'Corps étranger détecté (jeu de démonstration)', 'OUVERT'),
                                                                     (9006, 9001, 'Étiquetage erroné (jeu de démonstration)', 'OUVERT');