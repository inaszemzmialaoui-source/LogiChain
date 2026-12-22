# LogiChain — Partie A : Gestion des lots et traçabilité

## 1. Présentation générale

La Partie A de LogiChain concerne la gestion des produits, des lots et le suivi de leur parcours dans une chaîne d’approvisionnement pharmaceutique.

Elle permet de créer et consulter les lots, de suivre leurs changements d’état et de conserver l’historique des opérations réalisées.

Chaque lot possède ses propres informations : numéro, quantité, dates, produit associé et état courant. La traçabilité permet également d’identifier l’événement réalisé, l’acteur responsable et la date de l’opération.

## 2. Architecture de la Partie A

Le développement repose sur une architecture en couches inspirée du modèle MVC (Modèle–Vue–Contrôleur).

| Couche | Rôle |
|---|---|
| JSP | Affichage des pages et formulaires |
| Servlet | Réception et traitement des requêtes HTTP |
| Service | Gestion des règles métier |
| Entités JPA | Représentation des données |
| EntityManager | Gestion de la persistance |
| PostgreSQL | Stockage des données |

Les principales classes et Servlets identifiées sont :

- **Entités :** `Produit`, `Lot`, `EvenementTrace`.
- **Services :** `LotService`, `TracabiliteService`.
- **Servlets :** `CreerLotServlet`, `LotServlet`, `EtapeTransportServlet`, `ReceptionServlet`, `LivraisonServlet`, `HistoriqueServlet`, `ProduitServlet`.

## 3. Structure de la base de données

La base PostgreSQL contient principalement les tables suivantes :

| Table | Description |
|---|---|
| `produit` | Informations des produits |
| `lot` | Informations et état courant des lots |
| `evenement_trace` | Historique des événements |
| `acteur` | Comptes des acteurs |
| `role` | Rôles disponibles |
| `acteur_role` | Association entre acteurs et rôles |

Chaque lot est associé à un produit. Les événements de traçabilité sont associés aux lots et peuvent également référencer l’acteur responsable.

## 4. Gestion des produits et des lots

La gestion des produits permet de disposer des références auxquelles les lots sont rattachés.

La gestion des lots comprend :

- La création d'un nouveau lot.
- L'association du lot à un produit existant.
- La consultation de la liste des lots.
- L'affichage des informations principales.
- Le suivi de l'état courant de chaque lot.

La classe `Produit` représente un produit et la classe `Lot` représente un lot dans l'application.

## 5. Gestion du parcours et des transitions

Le parcours nominal d'un lot repose sur trois transitions principales :

| État initial | Nouvel état | Rôle autorisé |
|---|---|---|
| FABRIQUE | EN_TRANSIT | TRANSPORTEUR |
| EN_TRANSIT | EN_STOCK | ENTREPOT |
| EN_STOCK | LIVRE | ENTREPOT |

Chaque transition doit respecter l'état actuel du lot et le rôle de l'acteur connecté.

Les opérations principales sont prises en charge par :

- `EtapeTransportServlet` : passage du lot en transit.
- `ReceptionServlet` : réception du lot en entrepôt.
- `LivraisonServlet` : enregistrement de la livraison.

Une transition invalide doit être refusée sans modifier les données.

## 6. Traçabilité et historique

La traçabilité permet de conserver les événements réalisés sur chaque lot.

La classe `EvenementTrace` représente un événement contenant notamment :

- Le lot concerné.
- L'ancien état.
- Le nouvel état.
- L'acteur responsable.
- La date de l'opération.
- Les détails complémentaires.

`TracabiliteService` intervient dans la gestion et la consultation des événements.

La mise à jour de l'état du lot et l'enregistrement de son événement doivent être cohérents et réalisés dans une même transaction.

Le projet dispose également d'une protection en base de données empêchant la modification et la suppression des événements existants.

## 7. Interface utilisateur

L'interface est développée avec JSP, HTML, CSS et JavaScript.

Elle comprend notamment :

- Les pages de gestion des produits.
- Les formulaires de création des lots.
- La liste des lots.
- Les actions liées au parcours logistique.
- Les pages de consultation de l'historique.

Les fragments `header.jspf` et `footer.jspf` permettent de partager les éléments communs entre plusieurs pages.

Les actions proposées dans l'interface peuvent dépendre du rôle de l'utilisateur. Les autorisations doivent également être vérifiées côté serveur.

## 8. Configuration technique

Le projet utilise les éléments suivants :

- Java pour le développement.
- Maven pour la gestion du projet et des dépendances.
- Jakarta EE pour le développement web.
- JSP et Servlets pour l'application web.
- JPA pour la persistance.
- PostgreSQL pour la base de données.
- WildFly comme serveur d'application.

La connexion à PostgreSQL est configurée à travers une datasource JNDI :

`java:jboss/datasources/LogiChainDS`

## 9. Tests et validation

La validation de la Partie A repose sur des tests unitaires et des vérifications fonctionnelles.

Les principaux scénarios à vérifier sont :

- La création d'un lot associé à un produit existant.
- L'affichage des lots.
- Le respect des transitions autorisées.
- Le refus des transitions non autorisées.
- L'enregistrement des événements de traçabilité.
- La consultation de l'historique.

Lors de la vérification présentée dans le rapport technique, la commande suivante a abouti à `BUILD SUCCESS` :

```bash
mvn clean test package
```

Dix tests ont été exécutés sans échec ni erreur dans cette vérification.

## 10. Technologies utilisées

| Technologie | Utilisation |
|---|---|
| Java 17 | Développement |
| Jakarta EE | Application web |
| JSP / Servlets | Interface et contrôleurs |
| JPA / Hibernate | Persistance des données |
| PostgreSQL 16 | Base de données |
| WildFly 41 | Serveur d'application |
| Maven | Gestion et construction du projet |
| HTML / CSS / JavaScript | Interface utilisateur |

## 11. Conclusion

La Partie A constitue le cœur opérationnel du suivi des lots dans LogiChain. Elle permet de gérer les produits et les lots, de suivre leur parcours logistique et de conserver un historique des événements.

L'association entre les lots, les acteurs et les événements garantit une meilleure traçabilité des opérations. L'organisation en couches facilite également la séparation des responsabilités et la maintenance de l'application.
