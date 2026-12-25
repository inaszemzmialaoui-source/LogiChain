# LogiChain : application web de traçabilité des lots et de gestion des rappels

Projet de **Développement Web JEE** : ENSIASD, filière IL, S3, année 2026-2027. Encadrant : Pr. LAASSEM Brahim.

> [!CAUTION]
> ![QR Code Implémenté](https://img.shields.io/badge/QR_CODE-IMPL%C3%89MENT%C3%89_%26_FONCTIONNEL-DC2626?style=for-the-badge&logo=qrcode&logoColor=white)
>
> **Note à l'attention de l'encadrant :** la fonctionnalité d'identification par **QR code** (génération et scan pour chaque lot) est entièrement **implémentée et fonctionnelle**.  
> Elle n'a pas été incluse dans la vidéo de démonstration principale pour des raisons pratiques de capture vidéo (le scan physique nécessite un téléphone, une application de lecture externe et un second appareil pour filmer la manipulation).
## 1. Présentation générale

LogiChain suit un lot de sa fabrication à sa livraison et permet de réagir vite en cas de défaut.

**Problème.** Un lot passe entre plusieurs acteurs (fournisseur, transporteur, entrepôt, client). Il est difficile de savoir où il se trouve, quelles étapes il a traversées et, si un défaut est découvert, quels clients sont concernés.

**Solution.** Une application web centralisée qui :

- enregistre les produits, les lots et leurs changements d'état ;
- conserve un historique des événements, avec l'acteur responsable et la date ;
- relie un lot fini aux lots de composants utilisés pour le fabriquer ;
- retrouve, à partir d'un lot défectueux, les lots dérivés, les livraisons et les clients à prévenir ;
- limite les pages et les données visibles selon le rôle de l'utilisateur.

**Hors périmètre de cette version :** suivi GPS et capteurs IoT, intégration d'un ERP, blockchain réelle, codes-barres, facturation, application mobile native, Kafka, Neo4j et microservices.

### Équipe

| Partie | Responsable | Thème |
|---|---|---|
| A | ZEMZMI ALAOUI Inas | Produits, lots, parcours et historique |
| B | ABOUELKACEM Hamza | Généalogie, incidents, livraisons et rappels |
| C | AFTATI Wissal | Acteurs, sécurité et socle technique |

## 2. Architecture globale

L'application est un **monolithe modulaire** : un seul projet Maven, une seule base PostgreSQL, un seul fichier WAR déployé sur WildFly. Elle suit une architecture en couches inspirée du modèle MVC.

| Couche | Rôle |
|---|---|
| JSP / JSTL | Affichage des pages et formulaires |
| Servlets et filtres | Réception des requêtes HTTP, navigation, contrôle des accès |
| Services (CDI) | Règles métier et transactions |
| Entités JPA | Représentation des données |
| EntityManager (JTA) | Persistance et transactions |
| PostgreSQL | Stockage des données |

Les JSP sont placées sous `WEB-INF/` : elles ne sont atteignables qu'à travers une servlet, qui charge les données puis fait un `forward`.

### Répartition des parties

| Partie | Entités | Services | Servlets |
|---|---|---|---|
| A | `Produit`, `Lot`, `EvenementTrace` | `LotService`, `TracabiliteService` | `CreerLotServlet`, `LotServlet`, `EtapeTransportServlet`, `ReceptionServlet`, `HistoriqueServlet`, `ProduitServlet` |
| B | `CompositionLot`, `Incident`, `Livraison` | `GenealogieService`, `LivraisonService`, `IncidentService`, `RappelService` | `CompositionServlet`, `LivraisonServlet`, `IncidentServlet`, `RappelServlet` |
| C | `Acteur`, `Role` | `ActeurService`, `AuthentificationService`, `PorteeService`, `ContexteUtilisateur` | `LoginServlet`, `LogoutServlet`, `ActeurServlet`, `AccueilServlet` |

`LivraisonServlet` est partagée : la partie A l'utilise pour le passage direct d'un lot à l'état livré, la partie B pour l'enregistrement détaillé d'une livraison et pour la page du client.

### Dépendances entre les parties

La partie B dépend de A (lots, changement d'état avec événement de traçabilité) et de C (identité de l'utilisateur connecté). Ces deux dépendances passent par deux interfaces, `ActeurCourant` et `EtapeLot`, et par leurs adaptateurs. Les services de la partie B ne connaissent donc ni la session HTTP, ni la classe des services de A.

## 3. Organisation du dépôt

| Élément | Contenu |
|---|---|
| `pom.xml` | Dépendances et construction (Maven, packaging WAR) |
| `docker-compose.yml` | PostgreSQL 16 et WildFly pour l'exécution locale |
| `db/` | `01_schema.sql`, `02_donnees_demo.sql`, `migrations/`, `README.md` |
| `docs/partie-b/` | Jeux de données de la partie B pour les essais dans le navigateur |
| `wildfly/` | Script de configuration de la datasource |
| `src/main/java/com/logichain/` | Code Java : `entity`, `dto`, `service`, `servlet`, `filter`, `port`, `adapter`, `commun` et les composants de sécurité |
| `src/main/resources/META-INF/persistence.xml` | Unité de persistance `logichainPU` |
| `src/main/webapp/WEB-INF/` | `web.xml`, `beans.xml`, gabarit, vues JSP |
| `src/main/webapp/resources/`, `css/`, `js/` | Feuilles de style et JavaScript |
| `src/test/java/com/logichain/` | Tests unitaires et tests PostgreSQL |

Vues JSP principales :

| Dossier sous `WEB-INF/` | Pages |
|---|---|
| `auth/` | `login.jsp` |
| `partiec/` | `accueil.jsp`, `header-c.jspf`, `footer-c.jspf` |
| `lots/` | pages de la partie A, et `composition.jsp` (B) |
| `transport/` | `etape.jsp` (A) |
| `entrepot/` | `reception.jsp` (A), `livraison.jsp` (B) |
| `rappel/` | `declarer-incident.jsp`, `resultat.jsp` (B) |
| `client/` | `mes-livraisons.jsp` (B) |
| `admin/` | `acteurs.jsp` (C) |
| `erreur/` | `403.jsp`, `404.jsp` (C) |

## 4. Base de données

PostgreSQL contient **9 tables**.

| Table | Partie | Description |
|---|---|---|
| `produit` | A | Références des produits |
| `lot` | A | Informations et état courant des lots |
| `evenement_trace` | A | Historique des événements |
| `acteur` | C | Comptes des acteurs |
| `role` | C | Rôles disponibles |
| `acteur_role` | C | Association entre acteurs et rôles |
| `composition_lot` | B | Lien entre un lot fini (parent) et les lots utilisés (composants) |
| `incident` | B | Problèmes déclarés sur un lot |
| `livraison` | B | Livraison d'un lot à un client |

**Relations principales.**

- Un produit possède plusieurs lots.
- Un lot possède plusieurs événements de traçabilité.
- `composition_lot` a une clé primaire à deux colonnes (`lot_parent_id`, `lot_composant_id`) : un même lot peut être composant de plusieurs lots parents.
- Un lot peut avoir plusieurs incidents et plusieurs livraisons ; une livraison référence un client, qui est un acteur.
- Un acteur peut avoir plusieurs rôles, par `acteur_role`.

**Protection de l'historique.** Une protection en base empêche la modification et la suppression des événements existants.

**Scripts.** `db/01_schema.sql` (schéma commun), `db/02_donnees_demo.sql` (données de démonstration et comptes de test), `db/migrations/V002__acteurs_securite.sql`. Le fichier `db/README.md` donne l'ordre d'exécution.

## 5. Acteurs, authentification et sécurité (partie C)

**Gestion des acteurs et des rôles.** `ActeurService` regroupe les opérations sur les acteurs et les rôles. Une couche DAO (`ActeurRepository`, `ActeurRepositoryJpa`, `AuthentificationDao`, `PorteeRepositoryJpa`) isole l'accès aux données. L'interface `admin/acteurs.jsp` permet de les administrer.

**Authentification.** `LoginServlet` traite la connexion, `AuthentificationService` vérifie les informations, `PasswordUtil` assure le hachage et la vérification des mots de passe, `LogoutServlet` ferme la session. `SessionActeur` représente l'acteur connecté.

**Contrôle des accès.** Trois filtres se complètent :

| Filtre | Rôle |
|---|---|
| `AuthFilter` | Exige une session ouverte pour les pages protégées |
| `RoleFilter` | Contrôle les autorisations selon le rôle |
| `PorteeFilter` | Restreint les données selon la portée de l'utilisateur |

La politique d'accès est définie dans `logichain-acces.properties`. Les pages `erreur/403.jsp` et `erreur/404.jsp` s'affichent en cas d'accès interdit ou de ressource introuvable. Les droits sont toujours vérifiés **côté serveur**.

## 6. Produits, lots et traçabilité (partie A)

**Produits et lots.** Un lot a un numéro, une quantité, des dates, un produit associé et un état courant. La création d'un lot l'associe à un produit existant.

**Parcours nominal.** Trois transitions sont autorisées, chacune pour un rôle précis :

| État initial | Nouvel état | Rôle autorisé | Servlet |
|---|---|---|---|
| FABRIQUE | EN_TRANSIT | TRANSPORTEUR | `EtapeTransportServlet` |
| EN_TRANSIT | EN_STOCK | ENTREPOT | `ReceptionServlet` |
| EN_STOCK | LIVRE | ENTREPOT | `LivraisonServlet` |

Une transition invalide est refusée sans modifier les données.

**Historique.** Chaque événement (`EvenementTrace`) contient le lot, l'ancien et le nouvel état, l'acteur responsable, la date et des détails. `TracabiliteService` gère les événements. Le changement d'état et l'événement sont enregistrés dans **la même transaction**.

## 7. Généalogie, incidents, livraisons et rappels (partie B)

La partie B répond à la question centrale du projet : **lorsqu'un lot est déclaré défectueux, quels lots, quelles livraisons et quels clients sont concernés ?**

### 7.1 Composants

| Couche | Contenu |
|---|---|
| Base de données | `composition_lot`, `incident`, `livraison` |
| Entités | `CompositionLot` (clé composite `CompositionLotId`), `Incident` (statut `StatutIncident` : `OUVERT`, `CLOS`), `Livraison` |
| Services | `GenealogieService`, `LivraisonService`, `IncidentService`, `RappelService` |
| DTO | `ClientImpacteDto`, `LigneRappelDto`, `ResultatRappelDto`, `LotChoixDto`, `LotEnStockDto`, `ClientChoixDto`, `LotResumeDto`, `ComposantDto`, `LivraisonClientDto` |
| Contrôleurs | `CompositionServlet`, `LivraisonServlet`, `IncidentServlet`, `RappelServlet` |
| Vues JSP | `lots/composition.jsp`, `entrepot/livraison.jsp`, `rappel/declarer-incident.jsp`, `rappel/resultat.jsp`, `client/mes-livraisons.jsp` |
| Intégration | Interfaces `ActeurCourant` (identité de l'utilisateur connecté, partie C) et `EtapeLot` (passage d'un lot à l'état livré, partie A), avec leurs adaptateurs |

Les entités `Incident` et `Livraison` référencent les lots et les acteurs par leur identifiant : les clés étrangères sont dans la base, sans lier la partie B aux classes des autres parties.

### 7.2 Composition des lots

La relation est **orientée** : le lot *parent* est le lot fabriqué, le lot *composant* est celui qui a servi à le fabriquer. La page `lots/composition.jsp` permet d'ajouter un composant à un lot.

Règles appliquées :

- un lot ne peut pas être son propre composant, ni un composant en double ;
- la quantité utilisée est strictement positive, avec trois décimales au plus ;
- **les cycles sont refusés** : on ne peut pas ajouter un composant qui utilise déjà, directement ou non, le lot à composer (une requête récursive le détecte) ;
- un lot atteint par deux chemins (graphe en losange) reste autorisé ;
- deux ajouts simultanés sont sérialisés par un verrou de transaction, pour qu'ils ne puissent pas former un cycle à eux deux ;
- il n'y a ni suppression ni modification d'une composition : elle sert au calcul des rappels.

### 7.3 Calcul du rappel

Le rappel part du lot défectueux et suit la généalogie vers les lots **qui en dérivent** :

1. Le **lot défectueux lui-même** est inclus : il a pu être livré directement à un client.
2. Une requête récursive PostgreSQL remonte tous les lots parents, quel que soit le nombre de niveaux.
3. Les livraisons de ces lots sont retrouvées.
4. Les clients sont regroupés : le résultat distingue les **clients uniques**, les **lots concernés** et les **lignes de livraison**.

```sql
WITH RECURSIVE lots_impactes(id) AS (
    SELECT CAST(? AS BIGINT)              -- le lot défectueux lui-même
    UNION                                 -- UNION (et non UNION ALL) : élimine les doublons
    SELECT c.lot_parent_id
    FROM composition_lot c
    JOIN lots_impactes i ON c.lot_composant_id = i.id
)
SELECT ... FROM lots_impactes
JOIN livraison l ON l.lot_id = i.id
JOIN acteur a    ON a.id = l.client_id
...
```

**Exemple de jeu de test.** L2 et L4 utilisent L1, L3 utilise L2, L5 utilise L4, et L6 est un lot indépendant. Si L1 est déclaré défectueux, les lots L1, L2, L3, L4 et L5 sont concernés.

| Livraison | Client | Dans le rappel de L1 |
|---|---|---|
| L3 | C1 | oui |
| L5 | C2 | oui |
| L6 | C3 | non (lot indépendant) |

La page `rappel/resultat.jsp` affiche le lot d'origine, le statut de l'incident, le nombre de clients et de lots concernés, le temps de recherche, puis un tableau par client.

### 7.4 Incidents

- **Déclaration** (`rappel/declarer-incident.jsp`) : choix du lot et description du problème ; l'incident est créé au statut `OUVERT`, puis la page de résultat du rappel s'affiche.
- **Clôture** : un incident passe de `OUVERT` à `CLOS`. La condition sur le statut fait partie de la requête de mise à jour : deux clôtures simultanées ne peuvent pas réussir toutes les deux. La clôture est réservée à l'administrateur et ne se fait que par un formulaire POST avec confirmation.
- Après la clôture, le badge « Rappel » disparaît de la page des clients concernés.

### 7.5 Livraisons

La page `entrepot/livraison.jsp` enregistre la livraison d'un lot en stock à un client, avec une quantité et une date.

- Seul un lot à l'état `EN_STOCK` peut être livré.
- La quantité ne peut pas dépasser la quantité restante ; la ligne du lot est **verrouillée** pendant la transaction, ce qui évite qu'une livraison simultanée dépasse le stock.
- Quand toute la quantité du lot est livrée, le lot passe à l'état `LIVRE`, **par le service de la partie A**, dans la même transaction que la livraison : l'historique reçoit son événement.
- Après un enregistrement, une redirection évite le double envoi au rafraîchissement de la page.

### 7.6 Vue du client

La page `client/mes-livraisons.jsp` liste les livraisons du client connecté.

- Elle est réservée au rôle `CLIENT`.
- **L'identité du client vient de la session côté serveur**, jamais de l'adresse ou d'un formulaire : modifier un paramètre (`?clientId=…`) ne change rien.
- Un lot est marqué « Rappel » s'il porte un incident ouvert, ou si l'un de ses composants, directement ou non, en porte un. Le client ne voit ni la description de l'incident, ni les autres clients.
- La page est en lecture seule (toute requête POST est refusée) et n'est pas conservée dans le cache du navigateur.

## 8. Routes principales

| Adresse | Méthode | Servlet | Rôle prévu |
|---|---|---|---|
| `/login`, `/logout` | GET, POST | `LoginServlet`, `LogoutServlet` | tous |
| `/admin/acteurs` | GET, POST | `ActeurServlet` | ADMIN |
| `/lots`, `/lots/historique` | GET | `LotServlet`, `HistoriqueServlet` | selon la politique d'accès |
| `/produits` | GET, POST | `ProduitServlet` | ADMIN |
| `/lots/composition?lotId=…` | GET, POST | `CompositionServlet` | FOURNISSEUR, ADMIN |
| `/entrepot/livraison` | GET, POST | `LivraisonServlet` | ENTREPOT |
| `/client/mes-livraisons` | GET | `LivraisonServlet` | CLIENT |
| `/rappel/declarer` | GET, POST | `IncidentServlet` | ADMIN |
| `/rappel/resultat?incidentId=…` | GET | `RappelServlet` | ADMIN |
| `/rappel/cloturer` | POST | `RappelServlet` | ADMIN |

La politique d'accès de référence est celle de `logichain-acces.properties`. Les déclarations exactes des routes se trouvent dans les annotations `@WebServlet`.

## 9. Interface utilisateur

L'interface est développée avec JSP, JSTL, HTML, CSS et JavaScript, avec Bootstrap 5.

- **Gabarit commun** : une barre latérale (réductible), une barre supérieure et une zone principale. Il est fourni par `WEB-INF/header.jspf` et `footer.jspf` ; la partie C dispose aussi de `partiec/header-c.jspf` et `footer-c.jspf`.
- **Feuilles de style** : `resources/css/style.css`, `resources/css/style-partie-b.css` et `css/logichain-c.css`. La palette est celle de LogiChain : vert foncé, bleu foncé et noir, avec un corail pour les rappels et les actions dangereuses.
- **JavaScript** : `js/app.js` gère le comportement de la barre latérale ; SweetAlert2 affiche des messages de succès ou d'erreur.
- Les valeurs affichées sont échappées (`<c:out>`, `fn:escapeXml`) et les formulaires de modification utilisent la méthode POST.

## 10. Installation et exécution

**Prérequis :** JDK 17, Maven, Docker Desktop (PostgreSQL 16 et WildFly), Git.

1. Construire l'application :
   ```bash
   mvn clean package -DskipTests
   ```
   Le fichier `target/logichain.war` est produit.
2. Démarrer les services :
   ```bash
   docker compose up -d
   ```
3. Préparer la base : les scripts `db/01_schema.sql` et `db/02_donnees_demo.sql` initialisent la base au premier démarrage ; les migrations de `db/migrations/` s'appliquent ensuite, dans l'ordre indiqué par `db/README.md`.
4. Configurer la datasource JNDI `java:jboss/datasources/LogiChainDS` avec `wildfly/add-datasource.cli`. Pour utiliser une base PostgreSQL en ligne (Neon), adaptez l'adresse JDBC, l'utilisateur et le mot de passe de cette datasource, sans les écrire dans le dépôt.
5. Ouvrir `http://localhost:8080/logichain`.

Après toute modification du code, refaire l'étape 1 puis **recréer** le conteneur WildFly (`docker compose up -d --force-recreate --no-deps wildfly`), car le WAR est monté dans le conteneur. Une recréation efface la configuration ajoutée à la main sur le serveur.

## 11. Comptes de test

Conformément aux consignes de remise, les tests se font avec ces comptes. Le mot de passe est le même pour tous les rôles ; il est stocké haché (`PasswordUtil`).

| Rôle | Login | Mot de passe |
|---|---|---|
| Administrateur | `ENSIASD@admin.com` | `ENSIASD2026` |
| Fournisseur | `ENSIASD@FOURNISSEUR.com` | `ENSIASD2026` |
| Transporteur | `ENSIASD@TRANSPORTEUR.com` | `ENSIASD2026` |
| Entrepôt | `ENSIASD@ENTREPOT.com` | `ENSIASD2026` |
| Client | `ENSIASD@CLIENT.com` | `ENSIASD2026` |

Ces comptes sont dans `db/02_donnees_demo.sql` et dans la base en ligne.

**Scénario de démonstration :**

1. Le fournisseur crée un lot.
2. Le transporteur puis l'entrepôt enregistrent leurs étapes.
3. Le fournisseur ou l'administrateur compose un lot fini à partir de lots composants.
4. L'entrepôt enregistre la livraison à un client.
5. L'administrateur déclare un incident sur un lot composant ; le rappel affiche les lots dérivés et les clients concernés.
6. Le client voit le badge « Rappel » sur ses livraisons concernées.
7. L'administrateur clôture l'incident : le badge disparaît.
8. Un rôle sans droit sur une page reçoit une erreur 403.

## 12. Tests et validation

Les classes de tests sont dans `src/test/java/com/logichain/`. Les tests de règles s'exécutent sans base ; les tests de requêtes s'exécutent **sur PostgreSQL**, dans une base de test dédiée, et annulent leurs écritures à la fin.

| Test (partie B) | Nombre | Base requise |
|---|---|---|
| `RappelServiceTest` | 3 | non |
| `LivraisonServiceTest` | 10 | non |
| `CompositionServiceTest` | 7 | non |
| `MesLivraisonsRegleTest` | 3 | non |
| `IncidentServiceRegleTest` | 3 | non |
| `GenealogieServiceTest` | 7 | PostgreSQL |
| `LivraisonRequetesTest` | 4 | PostgreSQL |
| `CompositionRequetesTest` | 6 | PostgreSQL |
| `MesLivraisonsRequeteTest` | 8 | PostgreSQL |
| `IncidentClotureRequeteTest` | 5 | PostgreSQL |

Cas couverts : généalogie à un, deux et trois niveaux ; lot source livré directement ; lot sans livraison ; lot indépendant ; graphe en losange ; refus des cycles ; quantité de livraison ; isolation des livraisons entre clients ; badge de rappel ; clôture d'un incident. Pour les parties A et C : transitions autorisées et refusées, enregistrement des événements, authentification, accès par rôle et par portée.

```bash
# Tests sans base de données
mvn clean test

# Base de test (une seule fois)
docker compose exec postgres createdb -U <utilisateur> logichain_test
# puis appliquer db/01_schema.sql et les migrations sur logichain_test

# Tests PostgreSQL
mvn test -Dtest=GenealogieServiceTest \
  -Dtest.db.url=jdbc:postgresql://localhost:<port>/logichain_test \
  -Dtest.db.user=<utilisateur> -Dtest.db.password=<mot_de_passe>
```

Sous PowerShell, mettez chaque option `-D…` entre guillemets. Sans `test.db.url`, les tests PostgreSQL sont ignorés (`Skipped`), ce qui n'est pas une réussite.

**Résultats relevés.** Partie A : `mvn clean test package` a abouti à `BUILD SUCCESS`, avec dix tests sans échec. Partie B : lors de la vérification du 23/11/2026, les 26 tests de règles ont réussi (`Tests run: 26, Failures: 0, Errors: 0`).

Des jeux de données pour les essais dans le navigateur sont dans `docs/partie-b/` (lots, clients et incidents de démonstration).

## 13. Sécurité et bonnes pratiques

- **Authentification par session** et mots de passe **hachés** (`PasswordUtil`).
- **Contrôle d'accès côté serveur** par rôle (`RoleFilter`) et par portée (`PorteeFilter`) ; les actions sensibles vérifient aussi le rôle dans le service.
- **Identité du client lue côté serveur**, jamais depuis un paramètre d'adresse.
- **Intégrité** : le changement d'état d'un lot et son événement d'historique sont dans la même transaction ; verrous contre les accès simultanés (livraison, composition) ; clôture d'incident atomique.
- **Historique immuable** : protection en base contre la modification et la suppression des événements.
- **Requêtes paramétrées** et validation des saisies côté serveur (quantités, dates, identifiants, numéros).
- **Échappement des sorties** dans les JSP et redirection après chaque POST réussi.
- **Secrets** : aucun mot de passe de base de données dans le dépôt ; ils sont fournis par configuration au déploiement.

## 14. Démonstration en ligne

L'application est déployée sous forme d'un conteneur WildFly contenant le WAR, relié à une base PostgreSQL (Neon). Les identifiants de la base sont fournis au conteneur par variables d'environnement.

- URL de démonstration : *à renseigner avant la remise*
- Comptes : voir la section 11.

## 15. Limites connues et évolutions

**Limites connues.**

- Les notifications aux clients sont simulées : aucun e-mail ni SMS n'est envoyé.
- Il n'y a pas de jeton anti-CSRF sur les formulaires.
- Une composition erronée ne peut pas être corrigée depuis l'interface.
- La quantité utilisée dans une composition n'est pas déduite du stock du composant.
- Les sessions sont conservées en mémoire du serveur.

**Évolutions possibles.**

- Visualisation de la généalogie sous forme d'arbre interactif.
- Tableau de bord de rappel (clients touchés, lots concernés, quantités).
- Identification des lots par QR code.
- Historique d'audit enrichi.
- Notifications réelles et déploiement avec sauvegardes automatisées.

## 16. Technologies utilisées

| Technologie | Utilisation |
|---|---|
| Java 17 | Développement |
| Jakarta EE (Servlets, CDI, JPA, JTA) | Application web, injection, persistance, transactions |
| JPA / Hibernate | Persistance des données |
| JSP / JSTL | Interface utilisateur |
| PostgreSQL 16 | Base de données (requêtes récursives pour la généalogie) |
| Neon | PostgreSQL en ligne pour la démonstration |
| WildFly | Serveur d'application (version 41 dans la conception, image Docker `quay.io/wildfly/wildfly` en 42.0.0.Final lors des essais) |
| Maven | Gestion du projet et construction du WAR |
| Docker et Docker Compose | Exécution locale et déploiement |
| JUnit 5 | Tests |
| HTML, CSS, JavaScript | Interface utilisateur |
| Bootstrap 5, Bootstrap Icons, SweetAlert2 | Mise en forme, icônes, messages |
| Git et GitHub, IntelliJ IDEA | Travail collaboratif et développement |

## 17. Conclusion

LogiChain réunit trois parties complémentaires : la partie A suit les produits et les lots dans leur parcours et conserve un historique fiable, la partie B relie les lots entre eux pour retrouver les clients concernés par un défaut, et la partie C identifie les utilisateurs et contrôle ce que chacun peut voir ou faire.

L'ensemble forme une seule application cohérente : un monolithe Jakarta EE avec une base PostgreSQL commune, où l'enchaînement « création d'un lot, livraison, incident, rappel » peut être démontré de bout en bout avec les comptes de test.
