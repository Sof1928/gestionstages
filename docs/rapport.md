# Gestion des stages et du suivi des étudiants

**Rapport de mini-projet : Architectures logicielles évoluées, Framework Spring**

| | |
|---|---|
| Établissement | Institut International de Technologie (IIT), Université Nord-Américaine Privée |
| Enseignant | Mohamed Zayani |
| Année universitaire | 2026-2027 |
| Étudiant 1 : SSR et interface web | [À COMPLÉTER : nom et prénom] |
| Étudiant 2 : API REST et CSR | [À COMPLÉTER : nom et prénom] |
| Étudiant 3 : métier, persistance et intégration | [À COMPLÉTER : nom et prénom] |
| Dépôt GitHub | [À COMPLÉTER : adresse] |
| Vidéo de présentation | [À COMPLÉTER : adresse] |
| Date de remise | [À COMPLÉTER] |

## Sommaire

1. [Introduction et cahier des charges](#1-introduction-et-cahier-des-charges)
2. [Architecture logicielle](#2-architecture-logicielle)
3. [Conception UML](#3-conception-uml)
4. [Réalisation technique](#4-réalisation-technique)
5. [Collaboration et intégration](#5-collaboration-et-intégration)
6. [Tests et déploiement](#6-tests-et-déploiement)
7. [Conclusion](#conclusion)
8. [Annexes](#annexes)

---

## 1. Introduction et cahier des charges

### 1.1 Contexte

Un stage réunit trois personnes qui n'ont pas les mêmes besoins. L'administration doit savoir qui est en stage, où, et avec quel encadrant. L'enseignant doit suivre plusieurs étudiants sans perdre une réunion ou une remarque. L'étudiant doit montrer où en est son travail et retrouver les conseils reçus.

Sans outil commun, ces informations se dispersent entre des courriels, des tableurs et des documents partagés. Notre application les rassemble au même endroit et donne à chacun seulement ce qui le concerne.

### 1.2 Objectifs

Le projet a deux objectifs :

- **fonctionnel** : gérer les étudiants en stage, les entreprises d'accueil, les enseignants encadrants et les étapes du suivi ;
- **pédagogique** : construire avec Spring une application modulaire et évolutive, qui réunit deux façons de produire une interface web. Le rendu côté serveur (SSR) fabrique la page complète sur le serveur. Le rendu côté client (CSR) laisse le navigateur construire la page à partir de données reçues d'une API REST.

### 1.3 Acteurs

| Acteur | Son rôle dans l'application |
|---|---|
| Administrateur pédagogique | Prépare les stages : comptes, entreprises, affectations. Surveille l'ensemble par les statistiques |
| Enseignant encadrant | Suit les étudiants qui lui sont affectés : réunions, observations, validation des étapes |
| Étudiant stagiaire | Consulte son stage, déclare son avancement et dépose ses livrables |

Le tuteur en entreprise n'est pas un utilisateur. Son nom et son adresse email sont de simples informations du stage.

### 1.4 Exigences fonctionnelles

Le sujet demande douze fonctionnalités. Nous les numérotons de F1 à F12 pour les retrouver dans tout le rapport.

| N° | Acteur | Fonctionnalité | Interface |
|---|---|---|---|
| F1 | Administrateur | Gérer les étudiants et les enseignants | SSR |
| F2 | Administrateur | Gérer les entreprises d'accueil | SSR |
| F3 | Administrateur | Affecter un enseignant à un étudiant | SSR |
| F4 | Administrateur | Consulter les stages et leurs statistiques | SSR et CSR |
| F5 | Enseignant | Consulter les étudiants affectés | SSR |
| F6 | Enseignant | Gérer les réunions de suivi | SSR |
| F7 | Enseignant | Ajouter des observations et des recommandations | SSR |
| F8 | Enseignant | Valider les étapes du stage | SSR |
| F9 | Étudiant | Consulter les informations de son stage | CSR |
| F10 | Étudiant | Déclarer l'avancement de son travail | CSR |
| F11 | Étudiant | Déposer des informations ou des liens vers les livrables | CSR |
| F12 | Étudiant | Consulter les observations de l'encadrant | CSR |

Le sujet nomme les étapes du stage sans les définir. Nous en avons retenu cinq, dans un ordre fixe : cadrage, conception, réalisation, rapport et soutenance.

### 1.5 Règles de gestion

Ces règles complètent le sujet. Elles rendent le suivi cohérent.

| Thème | Règle |
|---|---|
| Stage | Un étudiant a un seul stage. La date de fin suit la date de début |
| Démarrage | Un stage passe de « planifié » à « en cours » seulement si l'étudiant a un encadrant dont le compte est actif |
| Fin | Un stage passe de « en cours » à « terminé » seulement si ses cinq étapes sont validées |
| Suivi | Réunions, observations, avancement et livrables ne changent que pendant un stage en cours |
| Validation | Une étape est validée si l'étudiant l'a déclarée à 100 % et si les étapes précédentes le sont déjà. Une étape validée ne change plus |
| Suppression | On ne supprime ni un étudiant qui a un stage, ni un enseignant qui encadre ou qui a écrit une observation, ni une entreprise qui accueille un stage. On désactive alors le compte |
| Propriétaire | Un enseignant n'ouvre que les dossiers de ses étudiants. Un étudiant n'ouvre que son propre stage |
| Unicité | Deux comptes n'ont pas le même email, deux étudiants n'ont pas le même matricule, deux entreprises n'ont pas le même nom |

### 1.6 Exigences non fonctionnelles

| Exigence | Réponse apportée |
|---|---|
| Modularité | Couches séparées, dépendances dans un seul sens |
| Évolutivité | Règles de gestion indépendantes de l'interface : la même règle sert aux pages SSR et à l'API |
| Sécurité | Mots de passe hachés, accès par rôle et par propriétaire, protection CSRF, données affichées échappées |
| Fiabilité | Validation côté serveur, transactions, contraintes en base, tests automatisés |
| Facilité d'utilisation | Messages en français près des champs, saisie conservée après une erreur, confirmation avant une suppression |
| Accessibilité | Champs étiquetés, navigation au clavier, information jamais portée par la seule couleur, pages lisibles sur téléphone |
| Performance | Une page de liste ne déclenche pas une requête par ligne |
| Portabilité | Une seule commande lance l'application et sa base avec Docker |

---

## 2. Architecture logicielle

### 2.1 Style retenu

Nous avons construit une **application monolithique en couches**, qui offre deux interfaces au-dessus des mêmes services.

Une couche ne connaît que celle du dessous :

```text
 Navigateur
     │  pages HTML (SSR)             │  JSON (CSR)
     ▼                               ▼
 controller.web                 controller.api        présentation
     └───────────────┬───────────────┘
                     ▼
                  service                             métier
                     ▼
                 repository                           persistance
                     ▼
              entity ── MySQL                         domaine et données
```

Le modèle MVC organise la partie SSR : le contrôleur reçoit la requête et prépare le modèle, Thymeleaf produit la vue. La partie CSR suit le style REST : une adresse désigne une ressource, la méthode HTTP indique l'action, le code de réponse indique le résultat.

### 2.2 Découpage logique

| Paquetage | Responsabilité | Ne fait jamais |
|---|---|---|
| `controller.web` | Lire un formulaire, choisir une page, rediriger | Appliquer une règle de gestion |
| `controller.api` | Lire et produire du JSON, choisir le code HTTP | Renvoyer une entité |
| `service` | Appliquer les règles, ouvrir les transactions, vérifier le propriétaire | Connaître HTTP ou HTML |
| `repository` | Lire et écrire en base | Décider si une action est permise |
| `entity` | Représenter les données et leur cohérence interne | Dépendre d'une autre couche |
| `dto` et `mapper` | Décrire les données échangées et les convertir | Accéder à la base |
| `security` | Connexion, rôles, erreurs 401 et 403 | Connaître les règles du stage |
| `exception` | Nommer les erreurs métier | Choisir un code HTTP |
| `config` | Premier administrateur, données de démonstration | Servir aux autres couches |

### 2.3 Pourquoi deux interfaces ?

Le sujet demande les deux approches. Nous les avons réparties selon l'usage, et non au hasard.

| | SSR : administrateur et enseignant | CSR : étudiant et statistiques |
|---|---|---|
| Usage | Listes et formulaires classiques | Une seule page, mise à jour souvent |
| Avantage | Simple, robuste, aucune logique dans le navigateur | Pas de rechargement, seules les données circulent |
| Prix à payer | Chaque action recharge la page | Il faut gérer le chargement, les erreurs et la session expirée |

Pour le CSR, nous avons choisi HTML, CSS et JavaScript natif, sans framework. L'interface contient deux pages : React ou Angular aurait ajouté des dépendances et une étape de compilation sans simplifier le code. Si l'interface grandit, l'API ne changera pas et un framework pourra remplacer ces fichiers.

Thymeleaf fournit l'enveloppe des pages CSR : le menu et le jeton CSRF. Aucune donnée du stage n'y figure ; toutes viennent de l'API.

### 2.4 Découpage physique

L'application s'exécute sur deux machines logiques :

- le **navigateur** affiche les pages et exécute le JavaScript ;
- le **serveur Docker** contient deux conteneurs : l'application Spring Boot, avec Tomcat intégré, et la base MySQL 8.4.

L'application est livrée en un seul fichier exécutable. Le navigateur ne parle qu'à elle, et elle seule parle à la base. Le port de MySQL n'est ouvert que sur la machine locale, pour le développement.

### 2.5 Justification et autres choix possibles

| Autre choix | Pourquoi nous l'avons écarté |
|---|---|
| Microservices | Le domaine est petit et très lié : un stage relie un étudiant, un enseignant et une entreprise. Séparer ces données ajouterait des appels réseau et des problèmes de cohérence sans bénéfice pour une équipe de trois |
| Tout en SSR | Le sujet demande une interface CSR, et l'étudiant profite d'une page qui se met à jour sans rechargement |
| Tout en CSR | Les écrans d'administration sont des formulaires simples : le rendu serveur demande moins de code |
| Jetons JWT pour l'API | L'API et les pages sont servies par la même application. Une session unique suffit, et on peut la fermer immédiatement à la déconnexion |
| Entités envoyées directement en JSON | Le mot de passe haché ou des données d'un autre utilisateur pourraient sortir. Un changement de table casserait aussi l'API |

Le découpage laisse une évolution possible : les services ne dépendent pas de l'interface. On peut ajouter une application mobile en réutilisant l'API, ou remplacer MySQL en modifiant surtout la configuration.

---

## 3. Conception UML

Les sources PlantUML sont dans le dossier `docs/uml/`. Elles ont été écrites à partir du code final : les noms de classes et de méthodes sont ceux de l'application.

### 3.1 Diagramme de paquetages

![Diagramme de paquetages](uml/paquetages.svg)

**Ce qu'il représente.** Les paquetages et leurs dépendances réelles, relevées dans les imports du code. Les pages Thymeleaf et les fichiers JavaScript y figurent aussi, car ils relient l'utilisateur aux contrôleurs.

**Pourquoi cette conception.** Les flèches vont toujours vers le bas : contrôleur, service, repository, entité. Aucun contrôleur n'accède à un repository, donc aucune interface ne peut contourner une règle. Les deux paquetages de contrôleurs restent séparés parce qu'ils ne répondent pas de la même façon à une erreur : l'un affiche une page, l'autre renvoie du JSON.

### 3.2 Diagrammes de classes par couche

#### Présentation SSR

![Contrôleurs SSR](uml/classes-presentation-ssr.svg)

**Ce qu'il représente.** Les contrôleurs MVC, leurs actions et les services appelés.

**Pourquoi cette conception.** Il y a un contrôleur par ressource : chacun reste court et facile à retrouver. La classe `Actions` regroupe un traitement commun à tous les formulaires : transformer une règle non respectée en message affichable. `EtudiantController` n'appelle aucun service, car il sert seulement la page de l'interface CSR.

#### Présentation REST

![Contrôleurs REST](uml/classes-presentation-rest.svg)

**Ce qu'il représente.** Les contrôleurs de l'API, les DTO échangés et la gestion des erreurs.

**Pourquoi cette conception.** L'API n'échange que des DTO. L'identifiant de l'étudiant vient de sa session et n'apparaît dans aucune adresse : il ne peut donc pas demander le stage d'un autre en changeant un nombre dans l'URL. `ErreursRest` donne la même forme à toutes les erreurs, ce qui simplifie le JavaScript.

#### Métier

![Services](uml/classes-metier.svg)

**Ce qu'il représente.** Les services, les composants qu'ils partagent et les exceptions métier.

**Pourquoi cette conception.** `AccesStage` est le point unique du contrôle par propriétaire. Tous les services de suivi passent par lui, et aucun contrôleur ne peut l'oublier. `GestionComptes` évite de dupliquer les règles sur l'email et le mot de passe entre étudiants et enseignants. Les services signalent un problème par une exception métier et ne connaissent pas HTTP.

#### Domaine

![Entités](uml/classes-domaine.svg)

**Ce qu'il représente.** Les entités JPA, leurs associations et les énumérations.

**Pourquoi cette conception.**

- `Utilisateur` est une classe abstraite dont héritent l'administrateur, l'enseignant et l'étudiant. Les trois partagent l'identité et la connexion ; chacun garde ses propres informations. Le rôle est donné par la classe : il ne peut pas la contredire.
- L'encadrant est lié à l'étudiant, comme le demande la fonctionnalité F3, et non au stage. On peut donc l'affecter avant même que le stage existe.
- Les étapes composent le stage. Le constructeur de `Stage` crée les cinq étapes : aucun appelant ne peut les oublier.
- `DeclarationAvancement` conserve chaque déclaration. L'encadrant voit ainsi l'évolution du travail, et pas seulement le dernier pourcentage.
- `Observation` garde son auteur, car l'encadrant peut changer pendant le stage.

#### Persistance

![Repositories](uml/classes-persistance.svg)

**Ce qu'il représente.** Les interfaces Spring Data JPA et leurs méthodes de recherche.

**Pourquoi cette conception.** Spring Data produit les requêtes à partir du nom des méthodes : nous n'écrivons que ce qui est particulier au projet. Les méthodes dont le nom contient `AvecDetails` chargent en une requête tout ce qu'une page affiche.

### 3.3 Diagramme de déploiement

![Diagramme de déploiement](uml/deploiement.svg)

**Ce qu'il représente.** Le navigateur, les deux conteneurs lancés par Docker Compose, leurs échanges, le volume et la configuration.

**Pourquoi cette conception.** Un conteneur par responsabilité permet de reconstruire l'application sans toucher à la base. Le volume conserve les données quand on recrée les conteneurs. Les mots de passe se trouvent dans un fichier `.env`, hors du dépôt et hors de l'image.

### 3.4 Diagramme de séquence SSR : ajouter une recommandation

![Séquence SSR](uml/sequence-ssr.svg)

**Ce qu'il représente.** Un encadrant envoie le formulaire d'observation. Le diagramme montre les trois issues : saisie invalide, stage d'un autre enseignant, succès.

**Pourquoi cette conception.** Deux contrôles se suivent. Spring Security vérifie le rôle avant le contrôleur ; le service vérifie ensuite que l'étudiant est bien affecté à cet enseignant. Après un succès, le serveur redirige le navigateur au lieu de renvoyer directement la page. Actualiser la page ne renvoie donc pas le formulaire une seconde fois.

### 3.5 Diagramme de séquence CSR : déclarer un avancement

![Séquence CSR](uml/sequence-csr.svg)

**Ce qu'il représente.** Un étudiant déclare son avancement. Le navigateur envoie du JSON, puis met la page à jour lui-même.

**Pourquoi cette conception.** Tous les appels passent par le module `api.js`, qui ajoute le jeton CSRF et traite la session expirée à un seul endroit. Après l'écriture, l'interface relit les données du serveur au lieu de deviner le nouvel état : ce qui est affiché est ce qui est enregistré.

La comparaison des deux diagrammes résume le projet : le service, le contrôle par propriétaire et la base jouent le même rôle dans les deux cas. Seule la façon de répondre change.

Les classes de sécurité ont leur propre diagramme, en annexe C.

---

## 4. Réalisation technique

### 4.1 Technologies

| Besoin | Technologie | Version |
|---|---|---|
| Langage | Java | 21 |
| Base de l'application | Spring Boot | 4.2.1 |
| Pages et API | Spring MVC | 7.1.1 |
| Vues SSR | Thymeleaf | 3.1.7 |
| Sécurité | Spring Security | 7.2.1 |
| Persistance | Spring Data JPA et Hibernate | 4.2.1 et 7.4.18 |
| Validation | Hibernate Validator | 9.1.6 |
| Base de données | MySQL (H2 en mémoire pour les tests) | 8.4 |
| Interface CSR | HTML, CSS, JavaScript natif et `fetch` | sans framework |
| Construction | Maven, par le script `mvnw` | |
| Conteneurs | Docker et Docker Compose | |

### 4.2 Interfaces SSR

Toutes les pages utilisent un gabarit commun, `fragments/gabarit.html` : en-tête, menu, messages et déconnexion. Le menu dépend du rôle.

Chaque formulaire suit le même déroulement :

1. `GET` affiche le formulaire, vide ou prérempli.
2. `POST` valide la saisie côté serveur.
3. En cas d'erreur, la même page revient avec un message près de chaque champ et la saisie conservée.
4. En cas de succès, le serveur redirige et affiche un message de confirmation.

L'action qui ajoute une observation illustre ce schéma :

```java
@PostMapping("/stages/{stageId}/observations")
String ajouterObservation(@AuthenticationPrincipal UtilisateurConnecte enseignant, @PathVariable Long stageId,
        @Valid @ModelAttribute("formulaire") ObservationFormulaire formulaire, BindingResult erreurs, Model modele,
        RedirectAttributes redirection) {
    if (!Actions.enregistrer(erreurs, () -> observations.ajouter(enseignant.getId(), stageId, formulaire))) {
        return afficherDossier(enseignant, stageId, modele);
    }
    redirection.addFlashAttribute("succes", formulaire.type().getLibelle() + " ajoutée.");
    return RETOUR_DOSSIER;
}
```

Le contrôleur ne contient aucune règle : il transmet l'identifiant de l'enseignant connecté, et le service décide.

| Page | Adresse | Fonctionnalité |
|---|---|---|
| Accueil de l'administrateur | `/admin` | F1 à F4 |
| Étudiants | `/admin/etudiants` | F1 |
| Enseignants | `/admin/enseignants` | F1 |
| Entreprises | `/admin/entreprises` | F2 |
| Affectation d'un encadrant | `/admin/etudiants/{id}/encadrant` | F3 |
| Stages et dossier d'un stage | `/admin/stages`, `/admin/stages/{id}` | F4 |
| Étudiants affectés | `/enseignant/etudiants` | F5 |
| Dossier d'un étudiant | `/enseignant/stages/{stageId}` | F6, F7, F8 |
| Réunion de suivi | `/enseignant/stages/{stageId}/reunions/nouvelle`, `/enseignant/reunions/{id}` | F6 |

Les captures de ces pages sont en annexe E.

### 4.3 API REST

| Méthode | Adresse | Rôle | Succès | Fonctionnalité |
|---|---|---|---|---|
| GET | `/api/etudiant/stage` | Son stage et ses étapes | 200 | F9 |
| GET | `/api/etudiant/observations` | Les observations reçues | 200 | F12 |
| GET | `/api/etudiant/reunions` | Ses réunions, en lecture seule | 200 | F9 |
| GET | `/api/etudiant/avancements` | L'historique de ses déclarations | 200 | F10 |
| POST | `/api/etudiant/etapes/{etapeId}/avancements` | Déclarer un avancement | 201 | F10 |
| GET | `/api/etudiant/livrables` | Ses livrables | 200 | F11 |
| POST | `/api/etudiant/livrables` | Déposer un livrable | 201 | F11 |
| PUT | `/api/etudiant/livrables/{id}` | Modifier un livrable | 200 | F11 |
| DELETE | `/api/etudiant/livrables/{id}` | Supprimer un livrable | 204 | F11 |
| GET | `/api/admin/statistiques` | Les indicateurs des stages | 200 | F4 |

Les adresses `/api/etudiant` sont réservées au rôle étudiant et `/api/admin` au rôle administrateur. Toute autre adresse sous `/api` est refusée.

Voici une déclaration d'avancement :

```http
POST /api/etudiant/etapes/3/avancements
Content-Type: application/json
X-CSRF-TOKEN: …

{ "pourcentage": 60, "description": "Module de demande terminé." }
```

### 4.4 Interface CSR

L'espace étudiant (`/etudiant`) et le tableau de bord (`/admin/statistiques`) reposent sur quatre modules JavaScript :

| Fichier | Rôle |
|---|---|
| `api.js` | Appels HTTP, jeton CSRF, erreurs, session expirée |
| `dom.js` | Construction sûre des éléments de la page |
| `etudiant.js` | Espace de l'étudiant |
| `statistiques.js` | Tableau de bord |

L'interface prévoit les situations que le SSR règle tout seul :

| Situation | Comportement |
|---|---|
| Chargement | Message d'attente |
| Liste vide | Phrase explicative à la place de la liste |
| Saisie refusée (400) | Message près du champ, saisie conservée |
| Règle non respectée (409) | Message du serveur affiché tel quel |
| Session expirée (401) | Retour à la connexion avec une explication |
| Serveur injoignable | Message clair, possibilité de réessayer |
| Étudiant sans stage | Page qui l'explique, sans formulaire inutile |
| Stage terminé | Données visibles, formulaires masqués |

Les données reçues deviennent des nœuds de texte, jamais du HTML. Un titre de livrable qui contient une balise `<script>` s'affiche donc comme du texte. Seules les adresses `http` et `https` deviennent des liens. Le serveur applique la même règle : il refuse par exemple un lien `javascript:`.

Le tableau de bord présente cinq indicateurs, puis la répartition des stages par statut et par entreprise. Les barres se trouvent dans un tableau qui contient aussi les nombres : l'information reste lisible sans la couleur et avec un lecteur d'écran.

### 4.5 Persistance

La base contient onze tables. Les choix principaux sont les suivants.

**Héritage.** Une table `utilisateurs` contient les colonnes communes ; `administrateurs`, `enseignants` et `etudiants` contiennent le reste. La connexion cherche un email dans une seule table, et chaque rôle garde ses propres colonnes obligatoires.

**Contraintes en base.** Les règles les plus importantes existent aussi dans la base : email unique, matricule unique, un seul stage par étudiant, date de fin après la date de début. Le service donne un message clair ; la contrainte protège les données si deux requêtes arrivent au même moment.

**Chargement des relations.** Toutes les relations sont chargées à la demande. Quand une page a besoin de détails, le repository les demande explicitement :

```java
@EntityGraph(attributePaths = { "etudiant.encadrant", "entreprise", "etapes" })
List<Stage> findAvecDetailsByOrderByDateDebutDesc();
```

Sans cela, afficher cinquante stages déclencherait une requête, puis d'autres pour chaque ligne : c'est le problème « N+1 ». Un test compte les requêtes et vérifie qu'il n'y en a qu'une.

**Transactions.** Les services sont en lecture seule par défaut ; les méthodes qui écrivent ouvrent une transaction d'écriture. L'option `open-in-view` est désactivée : une vue ne peut pas déclencher une requête cachée.

**Schéma.** Hibernate met le schéma à jour au démarrage. C'est suffisant pour ce projet. En production, un outil de migration comme Flyway donnerait un historique et un meilleur contrôle.

### 4.6 Validation

La saisie est contrôlée à trois niveaux :

| Niveau | Contrôle | Exemple |
|---|---|---|
| DTO | Forme de la saisie | Champ obligatoire, email valide, pourcentage entre 0 et 100 |
| Service | Règle de gestion | L'encadrant affecté a un compte actif |
| Base | Cohérence finale | Deux étudiants n'ont pas le même matricule |

Les DTO sont des `record` Java, donc immuables. Les annotations y décrivent les contraintes :

```java
public record AvancementRequete(@NotNull @Min(0) @Max(100) Integer pourcentage,
        @NotBlank @Size(max = 2000) String description) {
}
```

Les mêmes contraintes servent aux formulaires et à l'API. Les messages en français sont réunis dans `messages.properties`.

### 4.7 Gestion des erreurs

Les services lancent des exceptions métier. Deux classes les traduisent, l'une en page, l'autre en JSON.

| Situation | Code | En SSR | En REST |
|---|---|---|---|
| Saisie invalide | 400 | Formulaire réaffiché avec les messages | `ProblemDetail` avec un message par champ |
| Non connecté | 401 | Redirection vers `/connexion` | `ProblemDetail` |
| Mauvais rôle ou données d'un autre | 403 | Page 403 | `ProblemDetail` |
| Ressource absente | 404 | Page 404 | `ProblemDetail` |
| Règle non respectée | 409 | Message dans le formulaire ou la page ; page 409 sinon | `ProblemDetail` |
| Panne | 500 | Page 500, sans détail technique | `ProblemDetail`, sans détail technique |

Une remarque sur la première ligne : après une saisie invalide, la page SSR est renvoyée avec le code 200, car le navigateur reçoit bien la page demandée, avec ses messages.

`ProblemDetail` est le format standard des erreurs HTTP (RFC 9457). Voici la réponse à un visiteur non connecté :

```json
{
  "title": "Unauthorized",
  "status": 401,
  "detail": "Connectez-vous pour continuer."
}
```

### 4.8 Sécurité

| Risque | Protection |
|---|---|
| Vol de la base | Mots de passe hachés avec BCrypt |
| Accès à une page d'un autre rôle | Règles par adresse dans `SecurityConfig` |
| Accès aux données d'un autre utilisateur | Contrôle par propriétaire dans `AccesStage` |
| Requête envoyée par un autre site (CSRF) | Jeton exigé pour toute écriture, y compris avec `fetch` |
| Code injecté dans une page (XSS) | Échappement par Thymeleaf et par `dom.js`, liens limités à `http` et `https` |
| Découverte des comptes existants | Même message pour un compte inconnu et un mauvais mot de passe |
| Secret publié sur GitHub | Mots de passe dans `.env`, exclu du dépôt ; aucun mot de passe de base par défaut |
| Comptes de démonstration en production | Créés seulement avec le profil `dev`, désactivé par défaut |

Le contrôle par propriétaire tient en quelques lignes, à un seul endroit :

```java
void verifierEtudiant(Stage stage, Long etudiantId) {
    if (!stage.getEtudiant().getId().equals(etudiantId)) {
        throw new AccesRefuseException("Ce stage n'est pas le vôtre.");
    }
}
```

---

## 5. Collaboration et intégration

### 5.1 Répartition du travail

Le sujet répartit le travail en trois parties. Le découpage en couches suit cette répartition : chaque partie correspond à des paquetages différents.

| | Partie prévue par le sujet | Principaux dossiers | Contribution réelle |
|---|---|---|---|
| Étudiant 1 | SSR et interface web | `controller/web`, `templates`, `static/css` | [À COMPLÉTER] |
| Étudiant 2 | API REST et CSR | `controller/api`, `dto`, `static/js` | [À COMPLÉTER] |
| Étudiant 3 | Métier, persistance et intégration | `entity`, `repository`, `service`, Docker | [À COMPLÉTER] |

[À COMPLÉTER : outils d'aide utilisés, y compris les assistants d'intelligence artificielle, et ce que l'équipe a vérifié ou modifié elle-même]

### 5.2 Organisation GitHub

L'organisation proposée utilise une branche principale et trois branches de travail :

| Branche | Contenu |
|---|---|
| `main` | Version stable : le projet y compile et les tests passent |
| `feature/metier-jpa` | Entités, repositories, DTO, services, sécurité, Docker |
| `feature/ssr` | Gabarit, contrôleurs MVC, pages |
| `feature/api-csr` | Contrôleurs REST, erreurs JSON, interface JavaScript |

La première version complète a été regroupée sur une seule branche, `feature/application-complete`.

`feature/metier-jpa` est intégrée en premier, car les deux autres branches utilisent ses services et ses DTO. L'étudiant 2, chargé des DTO par le sujet, les commite donc dans cette branche. Le détail des commits et des Pull Requests se trouve dans [plan-git.md](plan-git.md).

[À COMPLÉTER : organisation réellement suivie, capture des branches et de l'historique]

### 5.3 Pull Requests

Chaque branche rejoint `main` par une Pull Request. Avant l'intégration, un autre membre relit le code et vérifie que `./mvnw clean verify` réussit.

| Pull Request | Auteur | Relecteur | Remarques et corrections |
|---|---|---|---|
| Métier et persistance | [À COMPLÉTER] | [À COMPLÉTER] | [À COMPLÉTER] |
| Interface SSR | [À COMPLÉTER] | [À COMPLÉTER] | [À COMPLÉTER] |
| API REST et CSR | [À COMPLÉTER] | [À COMPLÉTER] | [À COMPLÉTER] |

### 5.4 Résolution des conflits

Quelques fichiers appartiennent à plusieurs parties. Ce sont les endroits où un conflit est le plus probable :

| Fichier | Pourquoi | Comment limiter le risque |
|---|---|---|
| `pom.xml` | Chacun peut ajouter une dépendance | L'annoncer à l'équipe et l'ajouter dans un commit séparé |
| `SecurityConfig` | Les pages et l'API y ont leurs règles | Fixer les adresses avant de commencer |
| `style.css` | Utilisé par les pages SSR et CSR | Le garder dans une seule branche |
| DTO | Lus par les deux interfaces | Les faire évoluer dans la branche métier |

[À COMPLÉTER : conflits réellement rencontrés, fichiers concernés et solution choisie]

---

## 6. Tests et déploiement

### 6.1 Stratégie de test

Nous testons chaque couche avec l'outil le plus léger qui donne une réponse fiable.

| Niveau | Ce qu'il vérifie | Outils |
|---|---|---|
| Saisies | Contraintes des DTO | JUnit et Bean Validation, sans Spring |
| Services | Chaque règle de gestion, isolée | JUnit et Mockito |
| Persistance | Requêtes, contraintes, chargement des relations | `@DataJpaTest` et H2 |
| Contrôleurs | Pages et API, avec sécurité et base | `@SpringBootTest` et MockMvc |
| Application complète | Connexion réelle, pages d'erreur, liens | Serveur démarré et client HTTP |

Pour les contrôleurs, nous vérifions les mêmes cas : fonctionnement normal, saisie invalide, ressource absente, mauvais rôle et accès aux données d'un autre utilisateur.

Trois tests couvrent l'ensemble plutôt qu'une classe :

- `ParcoursStageIntegrationTest` déroule un stage entier, de la création des comptes à la fin du stage ;
- `ArriveeParRoleTest` se connecte avec chaque rôle, vérifie que la page d'arrivée répond 200, puis suit tous les liens pour détecter un lien mort ou un identifiant en double ;
- `PagesErreurTest` vérifie les pages d'erreur sur un vrai serveur.

### 6.2 Résultats

La commande `./mvnw clean verify`, lancée le 27 décembre 2026, donne :

```text
Tests run: 210, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

| Domaine | Tests |
|---|---|
| Services et règles de gestion | 51 |
| Contrôleurs SSR, pages d'erreur et parcours | 72 |
| Contrôleurs REST | 20 |
| Sécurité et connexion | 25 |
| Persistance | 24 |
| Saisies | 11 |
| Configuration et démarrage | 7 |
| **Total** | **210** |

L'annexe B indique le test principal de chaque fonctionnalité.

L'application a aussi été testée dans Chrome, sur une base neuve lancée avec Docker : 130 contrôles couvrent les douze fonctionnalités, la connexion, les droits d'accès, les saisies invalides, les listes vides et la conservation des données. Ces essais ont révélé deux défauts, corrigés et couverts chacun par un nouveau test. Le détail se trouve dans le [rapport de tests](rapport-tests.md).

### 6.3 Configuration Docker

Le `Dockerfile` comporte deux étapes. La première compile le projet avec un JDK 21. La seconde ne garde que le JRE et l'application : l'image finale ne contient ni Maven ni le code source, et le programme s'exécute avec un utilisateur sans droits d'administration.

`compose.yaml` décrit deux services :

| Service | Image | Port | Particularités |
|---|---|---|---|
| `mysql` | `mysql:8.4` | 3308, machine locale seulement | Volume `donnees_mysql`, contrôle de santé |
| `application` | Construite par le `Dockerfile` | 8080 | Attend que MySQL soit prêt, contrôle de santé sur `/connexion` |

L'ordre de démarrage compte. Un conteneur MySQL « démarré » n'accepte pas encore de connexions, surtout la première fois. L'application attend donc l'état `healthy`.

Résultat de `docker compose ps` après `docker compose up --build -d`, le 27 décembre 2026 :

```text
SERVICE       STATUS         PORTS
application   Up (healthy)   0.0.0.0:8080->8080/tcp
mysql         Up (healthy)   127.0.0.1:3308->3306/tcp
```

Les journaux confirment Java 21, MySQL 8.4.13 et le démarrage de l'application en 19 secondes sur la machine de test.

### 6.4 Procédure d'installation

Prérequis : Docker avec Compose. Java et Maven ne sont pas nécessaires.

1. Récupérer le projet : `git clone [À COMPLÉTER : adresse du dépôt]`
2. Copier la configuration : `cp .env.example .env`
3. Dans `.env`, choisir les deux mots de passe de la base.
4. Choisir le premier compte :
   - pour une démonstration, mettre `SPRING_PROFILES_ACTIVE=dev` ;
   - pour un usage réel, renseigner `ADMIN_EMAIL` et `ADMIN_MOT_DE_PASSE`.
5. Démarrer : `docker compose up --build -d`
6. Attendre l'état `healthy` : `docker compose ps`
7. Ouvrir <http://localhost:8080>

`docker compose down` arrête l'application et conserve les données.

---

## Conclusion

L'application couvre les douze fonctionnalités demandées. Chacune est utilisable depuis une page et vérifiée par au moins un test automatisé.

Le choix le plus utile a été de placer toutes les règles dans les services. Les pages Thymeleaf et l'API REST les partagent, et une règle corrigée l'est partout. La comparaison entre SSR et CSR montre aussi que le second demande plus de travail dans le navigateur : chargement, erreurs et session expirée ne sont plus gérés automatiquement.

L'application a des limites connues :

- un compte désactivé ne peut plus se connecter, mais une session déjà ouverte reste valable jusqu'à son expiration ;
- les listes ne sont pas paginées ;
- le JavaScript n'a pas de tests automatisés dans Maven ;
- les livrables sont des liens ou des textes : l'application ne stocke pas de fichiers, conformément au sujet.

Les prochaines évolutions possibles sont la pagination, la notification par email après une observation, la fermeture immédiate des sessions d'un compte désactivé et un outil de migration du schéma.

[À COMPLÉTER : bilan personnel de chaque membre, difficultés rencontrées et compétences acquises]

---

## Annexes

### Annexe A. Comptes de démonstration

Ils existent uniquement avec le profil `dev`. Le mot de passe est `demo1234` pour tous.

| Rôle | Email | Situation |
|---|---|---|
| Administrateur | `admin@demo.test` | |
| Enseignant | `sami.trabelsi@demo.test` | Encadre Amine et Rami |
| Enseignante | `leila.mansour@demo.test` | Encadre Yasmine et Omar |
| Étudiant | `amine.jaziri@demo.test` | Stage en cours, deux étapes validées |
| Étudiante | `yasmine.gharbi@demo.test` | Stage en cours, première étape à valider |
| Étudiant | `rami.ferchichi@demo.test` | Stage terminé |
| Étudiant | `omar.belhadj@demo.test` | Stage planifié |
| Étudiante | `ines.chaabane@demo.test` | Sans stage ni encadrant |

### Annexe B. Correspondance entre fonctionnalités et tests

| N° | Test principal |
|---|---|
| F1 | `AdminEtudiantControllerTest`, `AdminEnseignantControllerTest` |
| F2 | `AdminEntrepriseControllerTest` |
| F3 | `AdminEtudiantControllerTest.affecteUnEncadrant` |
| F4 | `AdminStageControllerTest`, `AdminApiControllerTest` |
| F5 | `EnseignantControllerTest.neListeQueSesEtudiants` |
| F6 | `ReunionControllerTest` |
| F7 | `EnseignantControllerTest.ajouteUneRecommandation` |
| F8 | `EnseignantControllerTest.valideUneEtapeDeclareeAuComplet` |
| F9 | `EtudiantApiControllerTest.consulteSonStageSansMotDePasse` |
| F10 | `EtudiantApiControllerTest.declareSonAvancement` |
| F11 | `EtudiantApiControllerTest.deposeModifieEtSupprimeUnLivrable` |
| F12 | `EtudiantApiControllerTest.consulteSeulementSesObservationsEtSesReunions` |

### Annexe C. Classes de sécurité

![Sécurité](uml/classes-securite.svg)

**Ce qu'il représente.** Les classes de l'application qui se branchent sur Spring Security.

**Pourquoi cette conception.** Deux chaînes de filtres partagent la même session. Sans connexion, une page redirige vers le formulaire, alors que l'API répond 401 en JSON. Un `fetch` redirigé vers une page HTML aurait été difficile à interpréter côté client.

### Annexe D. Autres documents du dépôt

- [Rapport de tests](rapport-tests.md)
- [Diagrammes UML et leurs sources](uml/README.md)
- [Décisions prises pendant le projet](decisions.md)
- [Plan Git](plan-git.md)
- [Scénario de la vidéo](scenario-video.md)

### Annexe E. Captures

| Capture | Image |
|---|---|
| Liste des étudiants, vue par l'administrateur | [À COMPLÉTER] |
| Formulaire avec des erreurs près des champs | [À COMPLÉTER] |
| Dossier d'un étudiant, vu par l'encadrant | [À COMPLÉTER] |
| Espace étudiant, sur ordinateur et sur téléphone | [À COMPLÉTER] |
| Tableau de bord des statistiques | [À COMPLÉTER] |
| Résultat de `./mvnw clean verify` | [À COMPLÉTER] |
| Résultat de `docker compose ps` | [À COMPLÉTER] |
