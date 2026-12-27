# Plan Git

Ce document propose une répartition du projet en trois branches et quatre Pull Requests.

**Ce plan n'a pas été suivi.** La première version complète a été commitée depuis un seul compte, sur la branche `feature/application-complete`. Le plan reste un modèle pour répartir la suite du travail : adapter alors les commandes, car les fichiers sont déjà commités.

## Avant de commencer

1. **Chacun commite son propre travail, depuis son propre compte.** Avant de commiter un fichier, il faut l'avoir écrit ou relu, et savoir l'expliquer. Le sujet demande une contribution visible de chaque membre : l'historique doit refléter ce qui s'est réellement passé.
2. **Partir de `main`.** Le dépôt GitHub était vide au départ. `main` doit contenir au moins le premier commit du projet, sinon aucune Pull Request n'est possible.
3. **Ne jamais ajouter `.env`.** Il contient les mots de passe et `.gitignore` l'exclut déjà. Vérifier avec `git status` avant chaque commit, et ne pas utiliser `git add .`.

Les commandes sont écrites pour Git Bash, à la racine du projet. Définir d'abord ces raccourcis dans le terminal :

```bash
J=src/main/java/tn/iit/gestionstages
T=src/test/java/tn/iit/gestionstages
R=src/main/resources
```

## Ordre d'intégration

| Ordre | Branche | Responsable selon le sujet | Dépend de |
|---|---|---|---|
| 0 | `main` | Équipe | |
| 1 | `feature/metier-jpa` | Étudiant 3 | `main` |
| 2 | `feature/ssr` | Étudiant 1 | Services et DTO de la PR 1 |
| 3 | `feature/api-csr` | Étudiant 2 | Services de la PR 1, gabarit de la PR 2 |
| 4 | `feature/metier-jpa`, de nouveau | Étudiant 3 | Application complète |

Créer chaque branche à partir de `main` à jour, après la fusion de la précédente. Pour garder les commits de chaque auteur, fusionner avec « Create a merge commit », et non avec « Squash and merge ».

Chaque membre peut travailler sur son ordinateur : cloner le dépôt, copier ses fichiers depuis le dossier commun (sans `.env`, `.git` ni `target`), puis lancer les commandes de sa branche.

## 0. Socle commun : `main`

```bash
git switch -c main
git add pom.xml mvnw.cmd .mvn .gitignore .gitattributes docs/sujet.pdf
git add --chmod=+x mvnw
git add $J/GestionstagesApplication.java $T/GestionstagesApplicationTests.java src/test/resources $R/application.properties
git commit -m "chore: initialiser le projet Spring Boot"
```

`--chmod=+x` rend `./mvnw` exécutable sous Linux et macOS. Windows n'enregistre pas ce droit tout seul.

## 1. `feature/metier-jpa` : PR 1

Le sujet confie les DTO à l'étudiant 2, mais les services en dépendent. Ils entrent donc dans cette première branche, avec un commit fait par l'étudiant 2.

```bash
git switch -c feature/metier-jpa

git add $J/entity $J/repository $T/repository
git commit -m "feat(domaine): ajouter les entités JPA et les repositories"

# Commit de l'étudiant 2
git add $J/dto $J/mapper $R/messages.properties $T/dto
git commit -m "feat(dto): définir les données échangées et leur validation"

git add $J/exception $J/service $J/config/MotDePasseConfig.java $T/service
git commit -m "feat(metier): ajouter les services et les règles de gestion"

git add $J/security $T/security/ControleAccesTest.java
git commit -m "feat(securite): séparer les accès par rôle et protéger l'API"

git add $J/config $T/config
git commit -m "feat(config): créer le premier administrateur et les données de démonstration"
```

**Titre :** Métier, persistance et sécurité

**Description :**

> Ajoute les entités, les repositories, les services et les règles d'accès.
>
> - Un stage naît avec ses cinq étapes et suit trois états : planifié, en cours, terminé.
> - `AccesStage` vérifie que le stage appartient bien à l'utilisateur.
> - Les comptes de démonstration existent seulement avec le profil `dev`.
>
> À vérifier : règles de suppression, validation des étapes dans l'ordre, absence de problème N+1.

## 2. `feature/ssr` : PR 2

```bash
git switch -c feature/ssr

git add $J/controller/web/AccueilController.java $R/templates/connexion.html $R/templates/fragments/gabarit.html $R/static/css $R/static/js/confirmation.js $T/security/ConnexionTest.java
git commit -m "feat(ssr): ajouter le gabarit commun et la page de connexion"

git add $J/controller/web/ErreursWeb.java $R/templates/error
git commit -m "feat(ssr): ajouter les pages d'erreur 403, 404, 409 et 500"

git add $J/controller/web/Actions.java $J/controller/web/AdminController.java $J/controller/web/AdminEtudiantController.java $J/controller/web/AdminEnseignantController.java $J/controller/web/AdminEntrepriseController.java
git add $R/templates/admin/accueil.html $R/templates/admin/etudiants $R/templates/admin/enseignants $R/templates/admin/entreprises $R/templates/fragments/champs.html $R/templates/fragments/comptes.html
git add $T/controller/ContexteWeb.java $T/controller/web/AdminControllerTest.java $T/controller/web/AdminEtudiantControllerTest.java $T/controller/web/AdminEnseignantControllerTest.java $T/controller/web/AdminEntrepriseControllerTest.java
git commit -m "feat(admin): gérer les étudiants, les enseignants et les entreprises"

git add $J/controller/web/AdminStageController.java $R/templates/admin/stages $R/templates/fragments/dossier.html $T/controller/web/AdminStageControllerTest.java
git commit -m "feat(admin): gérer les stages et leur dossier"

git add $J/controller/web/EnseignantController.java $J/controller/web/ReunionController.java $R/templates/enseignant $T/controller/web/EnseignantControllerTest.java $T/controller/web/ReunionControllerTest.java
git commit -m "feat(enseignant): suivre les étudiants, les réunions et les étapes"
```

**Titre :** Interface SSR de l'administrateur et de l'enseignant

**Description :**

> Ajoute les pages Thymeleaf des fonctionnalités F1 à F8.
>
> - Validation côté serveur, erreurs près des champs, saisie conservée.
> - Redirection après succès, confirmation avant suppression.
> - Pages d'erreur 403, 404, 409 et 500.
>
> Les pages `/admin/statistiques` et `/etudiant` arrivent avec la PR 3. Leurs liens ne fonctionnent pas avant.
>
> À vérifier : navigation au clavier, affichage sur téléphone, accès refusé avec un autre rôle.

## 3. `feature/api-csr` : PR 3

```bash
git switch -c feature/api-csr

git add $J/controller/api $T/controller/api
git commit -m "feat(api): exposer le suivi de l'étudiant et les statistiques"

git add $J/controller/web/EtudiantController.java $R/templates/etudiant $R/templates/fragments/csr.html $R/static/js/api.js $R/static/js/dom.js $R/static/js/etudiant.js
git commit -m "feat(csr): ajouter l'espace étudiant"

git add $R/templates/admin/statistiques.html $R/static/js/statistiques.js
git commit -m "feat(csr): ajouter le tableau de bord des statistiques"

git add $T/controller/web/Navigateur.java $T/controller/web/ArriveeParRoleTest.java $T/controller/web/PagesErreurTest.java
git commit -m "test: vérifier la connexion de chaque rôle et l'absence de lien mort"
```

**Titre :** API REST et interface CSR

**Description :**

> Ajoute l'API et les pages JavaScript des fonctionnalités F4 et F9 à F12.
>
> - L'API n'échange que des DTO ; ses erreurs suivent le format `ProblemDetail`.
> - Le jeton CSRF accompagne chaque écriture envoyée par `fetch`.
> - L'interface gère le chargement, les listes vides, les erreurs et la session expirée.
>
> À vérifier : codes 400, 401, 403, 404 et 409, et refus d'un lien `javascript:`.

## 4. `feature/metier-jpa` : PR 4

```bash
git switch feature/metier-jpa
git merge main

git add Dockerfile .dockerignore compose.yaml .env.example
git commit -m "build(docker): lancer l'application et MySQL avec Compose"

git add README.md docs
git commit -m "docs: ajouter le README, les diagrammes UML et le rapport"
```

**Titre :** Docker et documentation

**Description :**

> - Image Java 21 en deux étapes, exécutée sans droits d'administration.
> - MySQL 8.4 avec volume et contrôle de santé.
> - README, diagrammes, rapport et scénario de la vidéo.
>
> À vérifier : `docker compose up --build -d`, puis deux services `healthy`.

## Avant chaque fusion

- [ ] `./mvnw clean verify` réussit sur la branche. Nombre de tests attendu : 111 après la PR 1, 176 après la PR 2, 210 après la PR 3.
- [ ] Un autre membre a relu le code et laissé au moins une remarque ou une approbation.
- [ ] `git status` ne montre ni `.env`, ni fichier temporaire.
- [ ] La branche contient la dernière version de `main`.

En cas de conflit : `git fetch`, puis `git merge origin/main` dans la branche, corriger les fichiers, relancer les tests, et noter le conflit et sa solution dans la section 5.4 du [rapport](rapport.md).
