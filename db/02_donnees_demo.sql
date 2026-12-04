
-- Données de démonstration
-- Mots de passe hachés avec PBKDF2-HMAC-SHA256

INSERT INTO role(code) VALUES
                           ('FOURNISSEUR'),
                           ('TRANSPORTEUR'),
                           ('ENTREPOT'),
                           ('CLIENT'),
                           ('GESTIONNAIRE'),
                           ('ADMIN');

INSERT INTO acteur(nom, email, mot_de_passe, organisation) VALUES
                                                               (
                                                                   'PharmaLab',
                                                                   'fournisseur@demo.ma',
                                                                   'pbkdf2_sha256$600000$5OOBdpWORe4OKdrXfWLOmA==$IqICeuUpQqhpCPKmSg5YjtQMS8DlVKvWw+hK0dxmr5A=',
                                                                   'PharmaLab'
                                                               ),
                                                               (
                                                                   'TransMaroc',
                                                                   'transport@demo.ma',
                                                                   'pbkdf2_sha256$600000$PJsP8cylB71yq6dL1F0N+g==$yeK2dvLIIj+Vf8aD/FKFqAjxCadEdParosopN3VOnUw=',
                                                                   'TransMaroc'
                                                               ),
                                                               (
                                                                   'Entrepôt Marrakech',
                                                                   'entrepot@demo.ma',
                                                                   'pbkdf2_sha256$600000$M6N+RuNQq0vVfTbYKBOIuw==$Vt6TbtCSMA3pH9VqiBFIAt4hmik8P+07QZx0BGcQvXk=',
                                                                   'Entrepôt Marrakech'
                                                               ),
                                                               (
                                                                   'Pharmacie Atlas',
                                                                   'client@demo.ma',
                                                                   'pbkdf2_sha256$600000$l3a+VxsbiD7lKq2GagZodA==$09Gu3EPaNUw6447DRkURtutFB8+W5o68cjQXVzIWwZ4=',
                                                                   'Pharmacie Atlas'
                                                               ),
                                                               (
                                                                   'Admin Qualité',
                                                                   'admin@demo.ma',
                                                                   'pbkdf2_sha256$600000$tXyrLM2fo0/pSlElb93WfA==$5CKoDPLRTpNv7DBosr9MwgL63BVmke3vb4wWq4FCdDE=',
                                                                   'LogiChain'
                                                               );

INSERT INTO acteur_role VALUES
                            (1,1),
                            (2,2),
                            (3,3),
                            (4,4),
                            (5,6);

INSERT INTO produit(reference, nom, description) VALUES
    ('DOLI-500', 'Doliprane 500 mg', 'Boîte de 16 comprimés');
