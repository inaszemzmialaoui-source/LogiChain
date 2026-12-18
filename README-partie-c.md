# Partie C — Acteurs, sécurité et socle technique

## 1. Présentation

La Partie C de LogiChain est consacrée à la gestion des acteurs, à l'authentification, à la gestion des rôles et à la sécurisation des accès.

Elle constitue également une partie du socle technique de l'application, notamment à travers la configuration de la persistance, les filtres de sécurité et les composants communs.

## 2. Architecture de la Partie C

| Couche | Contenu |
|---|---|
| Base de données | Tables `acteur`, `role`, `acteur_role` |
| Entités | `Acteur`, `Role` |
| DAO | `ActeurRepository`, `ActeurRepositoryJpa`, `AuthentificationDao`, `PorteeRepositoryJpa` |
| Services | `ActeurService`, `AuthentificationService`, `PorteeService`, `ContexteUtilisateur` |
| Contrôleurs | `LoginServlet`, `LogoutServlet`, `ActeurServlet`, `AccueilServlet` |
| Filtres | `AuthFilter`, `RoleFilter`, `PorteeFilter` |
| Sécurité | `SessionActeur`, `PolitiqueAcces`, `PolitiqueMotDePasse`, `Roles` |
| Vues JSP | `auth/login.jsp`, `admin/acteurs.jsp`, `WEB-INF/partiec/accueil.jsp`, `erreur/403.jsp`, `erreur/404.jsp` |
| Configuration | `pom.xml`, `persistence.xml`, `web.xml`, `logichain-acces.properties` |

## 3. Base de données

La partie gestion des acteurs repose principalement sur les tables suivantes :

- `acteur` : contient les informations des acteurs.
- `role` : contient les rôles disponibles.
- `acteur_role` : associe les acteurs à leurs rôles.

Les scripts SQL concernés sont :

- `db/01_schema.sql`
- `db/02_donnees_demo.sql`
- `db/migrations/V002__acteurs_securite.sql`

Le fichier `db/README.md` présente les indications nécessaires à la préparation de la base de données.

## 4. Gestion des acteurs et des rôles

La gestion des acteurs est organisée autour des entités `Acteur` et `Role`.

Le service `ActeurService` regroupe les opérations de gestion des acteurs et des rôles.

La couche DAO assure l'accès aux données à travers les interfaces et leurs implémentations.

L'interface d'administration est disponible dans `admin/acteurs.jsp` et permet de gérer les acteurs selon les autorisations définies.

## 5. Authentification et sessions

L'authentification permet aux utilisateurs d'accéder à l'application avec leurs informations de connexion.

Les principaux composants sont :

- `LoginServlet` : traite les demandes de connexion.
- `AuthentificationService` : participe à la vérification des informations d'authentification.
- `PasswordUtil` : fournit les opérations liées à la vérification des mots de passe.
- `LogoutServlet` : gère la déconnexion.
- `SessionActeur` : représente le contexte de l'acteur connecté.

Les informations de l'utilisateur connecté sont utilisées pour déterminer ses droits d'accès.

## 6. Sécurité et contrôle des accès

La sécurité repose sur plusieurs filtres complémentaires :

### AuthFilter

Contrôle l'authentification et vérifie l'accès aux pages protégées.

### RoleFilter

Contrôle les autorisations selon les rôles des utilisateurs.

### PorteeFilter

Applique les restrictions d'accès aux données selon la portée de l'utilisateur.

La politique d'accès est notamment définie dans `logichain-acces.properties`.

Les pages `erreur/403.jsp` et `erreur/404.jsp` permettent d'afficher les pages correspondant aux erreurs d'accès interdit et de ressource introuvable.

## 7. Interface utilisateur et harmonisation graphique

Les vues de la Partie C comprennent la page de connexion, la gestion des acteurs, la page d'accueil et les pages d'erreur.

Le gabarit commun de la Partie C est organisé autour de :

- `WEB-INF/partiec/header-c.jspf`
- `WEB-INF/partiec/footer-c.jspf`

Un travail d'harmonisation graphique a été réalisé afin d'utiliser une structure commune avec une barre latérale, une barre supérieure et une zone principale de contenu.

Les fichiers utilisés sont :

- `resources/css/style.css`
- `resources/css/style-partie-b.css`
- `css/logichain-c.css`
- `js/app.js`

Le fichier `app.js` assure notamment le comportement de la barre latérale, avec sa réduction et son ouverture.

## 8. Configuration technique

Les principaux éléments de configuration sont :

- `pom.xml` : gestion des dépendances et construction du projet avec Maven.
- `persistence.xml` : configuration de l'unité de persistance JPA `logichainPU`.
- `web.xml` : configuration web de l'application.
- `logichain-acces.properties` : définition des règles d'accès.
- `db/` : scripts SQL, migrations et vérifications de la base.

L'application utilise PostgreSQL et le serveur d'applications WildFly.

## 9. Tests et vérifications

Les vérifications liées à cette partie concernent notamment :

- L'authentification des utilisateurs.
- La gestion des sessions.
- L'accès autorisé ou refusé selon les rôles.
- La restriction des données selon la portée de l'utilisateur.
- L'accès aux pages protégées.
- Le fonctionnement de l'interface de gestion des acteurs.

Les classes de tests sont organisées dans `src/test/java/com/logichain/`.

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

La Partie C apporte les mécanismes nécessaires à la gestion des acteurs, à l'authentification et à la sécurisation des accès dans LogiChain.

Elle permet de structurer les utilisateurs selon leurs rôles et de contrôler les fonctionnalités et les données auxquelles ils peuvent accéder.