# Gestion des stages et du suivi des étudiants

Mini-projet « Architectures logicielles évoluées : Framework Spring » (IIT, 2026-2027).
L'application gère les étudiants en stage, les entreprises d'accueil, les enseignants encadrants et les étapes du suivi.

| Rôle | Ce qu'il peut faire | Interface |
|---|---|---|
| Administrateur pédagogique | gérer étudiants, enseignants, entreprises et stages ; affecter un encadrant ; consulter les statistiques | SSR (Thymeleaf), statistiques en CSR |
| Enseignant encadrant | suivre ses étudiants, gérer les réunions, ajouter des observations, valider les étapes | SSR (Thymeleaf) |
| Étudiant stagiaire | consulter son stage et les observations, déclarer son avancement, déposer ses livrables | CSR (JavaScript et API REST) |

## Lancer avec Docker

Prérequis : Docker avec Compose. Java et Maven ne sont pas nécessaires.

1. Copier la configuration : `cp .env.example .env` (PowerShell : `Copy-Item .env.example .env`).
2. Dans `.env`, choisir `DB_MOT_DE_PASSE` et `DB_MOT_DE_PASSE_ROOT`. Pour essayer l'application avec des données fictives, mettre `SPRING_PROFILES_ACTIVE=dev`. Sinon, renseigner `ADMIN_EMAIL` et `ADMIN_MOT_DE_PASSE` pour créer le premier administrateur.
3. Démarrer : `docker compose up --build -d`
4. Attendre que les deux services soient `healthy` : `docker compose ps`
5. Ouvrir <http://localhost:8080>.

| Besoin | Commande |
|---|---|
| Lire les journaux | `docker compose logs -f application` |
| Arrêter en gardant les données | `docker compose down` |
| Changer de port | `APP_PORT` et `DB_PORT` dans `.env` |

Les mots de passe MySQL sont enregistrés dans le volume au premier démarrage : les changer ensuite dans `.env` ne suffit pas.

### Comptes de démonstration

Ils existent uniquement avec le profil `dev`. Le mot de passe est `demo1234` pour tous.

| Rôle | Email |
|---|---|
| Administrateur | `admin@demo.test` |
| Enseignant | `sami.trabelsi@demo.test`, `leila.mansour@demo.test` |
| Étudiant en stage | `amine.jaziri@demo.test`, `yasmine.gharbi@demo.test` |
| Étudiant, stage terminé | `rami.ferchichi@demo.test` |
| Étudiant, stage planifié | `omar.belhadj@demo.test` |
| Étudiante sans stage | `ines.chaabane@demo.test` |

## Développer

Prérequis : JDK 21 ou plus récent, et la base de données : `docker compose up -d mysql`.

```bash
# Tests, sur une base H2 en mémoire
./mvnw clean verify

# Application, avec le mot de passe choisi dans .env
DB_MOT_DE_PASSE=... SPRING_PROFILES_ACTIVE=dev ./mvnw spring-boot:run
```

Sous PowerShell, définir d'abord `$env:DB_MOT_DE_PASSE` et `$env:SPRING_PROFILES_ACTIVE`, puis lancer `.\mvnw spring-boot:run`.

## Organisation du code

```text
src/main/java/tn/iit/gestionstages
├── controller/web   contrôleurs MVC (SSR) et pages d'erreur
├── controller/api   contrôleurs REST et erreurs ProblemDetail
├── service          règles de gestion, transactions, contrôle par propriétaire
├── repository       accès aux données (Spring Data JPA)
├── entity           entités JPA et énumérations
├── dto, mapper      données échangées avec les interfaces, et leur conversion
├── security         connexion, rôles, erreurs 401 et 403
├── exception        exceptions métier
└── config           premier administrateur, données de démonstration
src/main/resources
├── templates        pages Thymeleaf
└── static           CSS et JavaScript
```

## Documentation

- [Rapport](docs/rapport.md)
- [Rapport de tests](docs/rapport-tests.md)
- [Diagrammes UML](docs/uml/README.md)
- [Décisions](docs/decisions.md)
- [Scénario de la vidéo](docs/scenario-video.md)
- [Plan Git](docs/plan-git.md)
