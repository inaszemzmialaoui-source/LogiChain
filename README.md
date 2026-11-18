# LogiChain
Plateforme de traçabilité & supply chain multi-acteurs (Jakarta EE 10, WildFly, PostgreSQL, JSP + Bootstrap).

## Répartition
- **Partie A** (branche `partie-a`) : lots et parcours (produit, lot, evenement_trace, machine à états)
- **Partie B** (branche `partie-b`) : généalogie, incident et rappel
- **Partie C** (branche `partie-c`) : acteurs, sécurité, socle technique

## Lancer le projet
1. Base de données : `docker compose up -d` (PostgreSQL sur le port 5432, schéma + données de démo chargés automatiquement)
2. WildFly 30+ : installer le driver PostgreSQL puis exécuter `wildfly/add-datasource.cli` (voir le fichier)
3. IntelliJ : Run > WildFly Local > artefact `logichain:war exploded`
4. Ouvrir http://localhost:8080/logichain

## Règles Git
- Chaque membre travaille sur sa branche et ne touche que ses fichiers
- `git pull origin main` régulièrement
- Pull Request vers `main`, relue par un autre membre
