-- Données de démo (mots de passe en clair uniquement pour la démo ; partie C les hachera)
INSERT INTO role(code) VALUES ('FOURNISSEUR'),('TRANSPORTEUR'),('ENTREPOT'),('CLIENT'),('GESTIONNAIRE'),('ADMIN');

INSERT INTO acteur(nom, email, mot_de_passe, organisation) VALUES
 ('PharmaLab',        'fournisseur@demo.ma', 'demo', 'PharmaLab'),
 ('TransMaroc',       'transport@demo.ma',   'demo', 'TransMaroc'),
 ('Entrepôt Marrakech','entrepot@demo.ma',   'demo', 'Entrepôt Marrakech'),
 ('Pharmacie Atlas',  'client@demo.ma',      'demo', 'Pharmacie Atlas'),
 ('Admin Qualité',    'admin@demo.ma',       'demo', 'LogiChain');

INSERT INTO acteur_role VALUES (1,1),(2,2),(3,3),(4,4),(5,6);

INSERT INTO produit(reference, nom, description) VALUES
 ('DOLI-500', 'Doliprane 500 mg', 'Boîte de 16 comprimés');
