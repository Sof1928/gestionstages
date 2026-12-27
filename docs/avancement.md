# Avancement

Une tâche est cochée seulement après vérification.

**Base commune**

- [x] T01. État initial et inventaire : `./mvnw test`, 118 tests, 0 échec, 0 ignoré (27/12/2026)
- [x] T02. Gestion des erreurs SSR et REST : `PagesErreurTest`, `ErreursRestTest`, `ControleAccesTest`
- [x] T03. Gabarit Thymeleaf commun : `AdminControllerTest`, `ArriveeParRoleTest`, affichage contrôlé dans Chrome à 1280 et 375 pixels

**SSR**

- [x] T04. Administrateur : étudiants, enseignants, entreprises : `AdminEtudiantControllerTest`, `AdminEnseignantControllerTest`, `AdminEntrepriseControllerTest`
- [x] T05. Administrateur : stages et affectation d'un encadrant : `AdminStageControllerTest`, `AdminEtudiantControllerTest`
- [x] T06. Enseignant : étudiants affectés, détail du stage, réunions : `EnseignantControllerTest`, `ReunionControllerTest`
- [x] T07. Enseignant : observations, recommandations, validation des étapes : `EnseignantControllerTest`

**REST et CSR**

- [x] T08. API `/api/etudiant` : `EtudiantApiControllerTest`
- [x] T09. API `/api/admin` : `AdminApiControllerTest`
- [x] T10. Interface CSR `/etudiant` : parcours joué dans Chrome : données, erreurs, échappement, session expirée
- [x] T11. Tableau de bord CSR des statistiques : parcours joué dans Chrome

**Docker**

- [x] T12. Dockerfile, Compose, README : `docker compose up --build -d`, deux services `healthy`, connexion des huit comptes de démonstration

**Livrables**

- [x] T13. Diagrammes PlantUML : dix diagrammes générés sans erreur et commentés
- [x] T14. Rapport, scénario vidéo, plan Git : liens vérifiés ; plan Git rejoué dans un dépôt temporaire. Les passages `[À COMPLÉTER]` attendent l'équipe

## Résultat final (27/12/2026)

`./mvnw clean verify` : 210 tests, 0 échec, 0 ignoré, dont les 118 tests d'origine. Dans Chrome, sur une base neuve : 130 contrôles, 0 échec. Détail dans le [rapport de tests](rapport-tests.md).

## Inventaire de départ (T01)

### Services existants

| Service | Rôle | Opérations |
|---|---|---|
| `AdministrateurService` | système | existence, création du premier compte |
| `EtudiantService` | administrateur | lister, lister sans stage, consulter, créer, modifier, affecter un encadrant, activer ou désactiver, supprimer |
| `EnseignantService` | administrateur | lister, lister les actifs, consulter, créer, modifier, activer ou désactiver, supprimer |
| `EntrepriseService` | administrateur | lister, consulter, créer, modifier, supprimer |
| `StageService` | administrateur, enseignant, étudiant | lister, consulter, créer, modifier, changer le statut, supprimer, lister les étudiants encadrés, consulter pour l'étudiant |
| `DossierService` | administrateur, enseignant | dossier complet d'un stage |
| `EtapeService` | étudiant, enseignant | déclarer un avancement, lister les déclarations, valider une étape |
| `ReunionService` | enseignant, étudiant | consulter, créer, modifier, supprimer, lister pour l'étudiant |
| `ObservationService` | enseignant, étudiant | ajouter, lister pour l'étudiant |
| `LivrableService` | étudiant | lister, déposer, modifier, supprimer |
| `StatistiquesService` | administrateur | calculer |

### Routes prévues par la sécurité

| Route | Accès |
|---|---|
| `/connexion`, `/css/**`, `/js/**`, `/favicon.ico` | public |
| `/admin/**`, `/api/admin/**` | `ADMIN` |
| `/enseignant/**` | `ENSEIGNANT` |
| `/etudiant/**`, `/api/etudiant/**` | `ETUDIANT` |
| autres routes `/api/**` | refusées |
| autres pages | utilisateur connecté |
