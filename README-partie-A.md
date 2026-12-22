# Partie A : Lots, parcours et historique de traçabilité

## 1. Présentation

La Partie A de LogiChain est consacrée à la gestion des produits et des lots, à leur progression dans la chaîne d'approvisionnement et à l'historique de traçabilité.

Elle représente le chemin nominal de l'application : de la fabrication d'un lot jusqu'à sa livraison. Le cas d'étude est la chaîne du lait d'une coopérative comme COPAG (Taroudant), avec des données de démonstration fictives.

## 2. Architecture de la Partie A

| Couche | Contenu |
|---|---|
| Base de données | Tables `produit`, `lot`, `evenement_trace` |
| Entités | `Produit`, `Lot`, `EvenementTrace` |
| Services | `LotService`, `TransitionService`, `TracabiliteService` |
| Contrôleurs | `ProduitServlet`, `CreerLotServlet`, `LotServlet`, `EtapeTransportServlet`, `ReceptionServlet`, `LivraisonServlet`, `HistoriqueServlet` |
| Vues | Pages JSP, `header.jspf`, `footer.jspf`, CSS, `app.js` |

La JSP affiche, la Servlet reçoit et délègue, le service applique les règles et JPA assure la persistance.

## 3. Base de données

La Partie A repose sur les tables suivantes :

- `produit` : contient les produits suivis.
- `lot` : contient les informations et l'état courant des lots. Chaque lot est rattaché à un produit.
- `evenement_trace` : contient l'historique. Chaque événement concerne un lot et référence un acteur.

Un trigger PostgreSQL interdit les `UPDATE` et les `DELETE` sur `evenement_trace`. Une erreur se corrige en ajoutant un nouvel événement. Les scripts SQL de cette protection doivent être exécutés sur toute base neuve.

## 4. Gestion des produits et des lots

`ProduitServlet` permet de consulter et de gérer les produits.

La création d'un lot (numéro, quantité, dates, produit associé) passe par `CreerLotServlet`. `LotServlet` affiche la liste des lots avec leur état courant.

`LotService` regroupe les opérations de gestion des lots.

## 5. Cycle de vie et transitions

Les états d'un lot sont : `FABRIQUE`, `EN_TRANSIT`, `EN_STOCK`, `LIVRE`, `BLOQUE` et `RAPPELE`. Les états `BLOQUE` et `RAPPELE` sont gérés avec la Partie B.

| État de départ | Nouvel état | Rôle autorisé | Action |
|---|---|---|---|
| `FABRIQUE` | `EN_TRANSIT` | TRANSPORTEUR | Prise en charge |
| `EN_TRANSIT` | `EN_STOCK` | ENTREPOT | Réception |
| `EN_STOCK` | `LIVRE` | ENTREPOT | Livraison |

Toute autre transition est refusée sans modifier les données. Ces règles sont appliquées par `TransitionService`.

## 6. Traçabilité

Chaque changement d'état crée un événement indiquant le lot, l'ancien état, le nouvel état, l'acteur, la date et les détails.

La mise à jour du lot et la création de l'événement sont réalisées dans une seule transaction : les deux sont enregistrées ensemble ou pas du tout.

`HistoriqueServlet` permet de consulter l'historique d'un lot ou l'historique général.

## 7. Sécurité et contrôle des accès

La Partie A utilise l'authentification et les filtres fournis par la Partie C (`AuthFilter`, `RoleFilter`, `PorteeFilter`).

Chaque profil voit les actions qui le concernent et les droits sont vérifiés côté serveur.

## 8. Configuration technique

- JDK 17 et Maven 3.9.x.
- WildFly 41.0.1.Final, avec le pilote JDBC PostgreSQL 42.7.14 installé comme module.
- PostgreSQL 16, en local ou hébergé sur Neon.
- Déploiement en un seul fichier WAR.

## 9. Tests et vérifications

Les vérifications liées à cette partie concernent notamment :

- La création et la consultation des lots.
- Les transitions autorisées et refusées, selon l'état et le rôle (`TransitionServiceTest`).
- L'enregistrement des événements de traçabilité.
- La protection de l'historique contre la modification et la suppression.

## 10. Technologies utilisées

| Technologie | Utilisation |
|---|---|
| Java 17 | Développement serveur |
| Jakarta EE | Composants web |
| JSP / JSTL | Interfaces utilisateur |
| JPA / Hibernate | Persistance |
| PostgreSQL | Base de données |
| WildFly 41 | Serveur d'applications |
| Maven | Construction du projet |
| HTML, CSS, JavaScript | Interface utilisateur |
| Bootstrap 5 | Mise en forme |

## 11. Conclusion

La Partie A assure le suivi des lots de la fabrication à la livraison. Elle permet de connaître l'état d'un lot, les étapes par lesquelles il est passé, l'acteur de chaque opération et sa date.
