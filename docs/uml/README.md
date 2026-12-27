# Diagrammes UML

Chaque diagramme existe en deux fichiers : la source PlantUML (`.puml`) et l'image (`.svg`).
Après une modification du code, corriger la source, puis régénérer les images depuis la racine du projet :

```bash
docker run --rm -v "$PWD/docs/uml:/data" plantuml/plantuml -tsvg -charset UTF-8 "/data/*.puml"
```

## 1. Paquetages

![Diagramme de paquetages](paquetages.svg)

**Ce qu'il représente.** Les paquetages de l'application et leurs dépendances réelles, relevées dans les imports du code. Les ressources web (`templates`, `static`) y figurent aussi, car elles relient les deux interfaces aux contrôleurs.

**Pourquoi cette conception.** Les dépendances vont toujours dans le même sens : contrôleur, service, repository, entité. Aucun contrôleur n'accède à un repository. On peut donc changer une page sans toucher aux règles de gestion, et changer la base sans toucher aux pages. Les paquetages `web` et `api` sont séparés parce qu'ils ne répondent pas de la même façon, mais ils partagent les mêmes services : une règle n'est écrite qu'une fois.

## 2. Classes de la couche présentation SSR

![Contrôleurs SSR](classes-presentation-ssr.svg)

**Ce qu'il représente.** Les contrôleurs MVC, leurs actions et les services qu'ils appellent. `ErreursWeb` produit les pages 404 et 409. `Actions` transforme une règle non respectée en message affichable.

**Pourquoi cette conception.** Il y a un contrôleur par ressource gérée : chacun reste court et facile à retrouver. `Actions` évite de répéter le même traitement d'erreur dans tous les formulaires. `EtudiantController` ne dépend d'aucun service : il sert seulement la page vide de l'interface CSR.

## 3. Classes de la couche présentation REST

![Contrôleurs REST](classes-presentation-rest.svg)

**Ce qu'il représente.** Les contrôleurs de l'API, les DTO qu'ils échangent et la gestion des erreurs au format `ProblemDetail`.

**Pourquoi cette conception.** L'API n'expose que des DTO : aucune entité, donc aucun mot de passe haché, ne peut sortir par erreur. L'identifiant de l'étudiant vient de la session et ne figure dans aucune adresse : un étudiant ne peut pas demander le stage d'un autre. `RouteInconnueController` garantit qu'une adresse inconnue reçoit elle aussi une réponse JSON.

## 4. Classes de la couche métier

![Services](classes-metier.svg)

**Ce qu'il représente.** Les services, les deux composants qu'ils partagent (`GestionComptes` et `AccesStage`) et les exceptions métier avec le code HTTP correspondant. Les types de retour sont omis pour garder le diagramme lisible : ce sont des DTO.

**Pourquoi cette conception.** Tous les services de suivi passent par `AccesStage` : le contrôle « ce stage est-il le vôtre ? » n'existe qu'à un seul endroit et ne peut pas être oublié dans un contrôleur. `AccesRefuseException` hérite de l'exception de Spring Security : un refus par propriétaire suit donc le même chemin qu'un refus par rôle. Les services ne connaissent pas HTTP ; ce sont les contrôleurs d'erreurs qui choisissent la réponse.

## 5. Classes de la couche domaine

![Entités](classes-domaine.svg)

**Ce qu'il représente.** Les entités JPA, leurs attributs, leurs associations et les énumérations.

**Pourquoi cette conception.**

- `Utilisateur` est abstrait, avec une table par classe (`JOINED`). La connexion cherche dans une seule table, et chaque rôle garde ses propres colonnes obligatoires. Le rôle dépend de la classe : il ne peut pas contredire le type du compte.
- L'encadrant est lié à l'étudiant, et non au stage, comme le demande le sujet : « affecter un enseignant à un étudiant ».
- `Etape` est une composition : un stage naît avec ses cinq étapes, et elles disparaissent avec lui.
- `Observation` garde son auteur, car l'encadrant d'un étudiant peut changer pendant le stage.
- `DeclarationAvancement` conserve l'historique ; `Etape` garde seulement le dernier pourcentage.

## 6. Classes de la couche persistance

![Repositories](classes-persistance.svg)

**Ce qu'il représente.** Les interfaces Spring Data JPA et leurs méthodes de recherche. Une seule flèche indique que tous les repositories héritent de `JpaRepository`.

**Pourquoi cette conception.** Spring Data écrit les requêtes à partir du nom des méthodes, ce qui évite du code répétitif. Les méthodes `AvecDetails` et `AvecStage` chargent en une requête tout ce que l'appelant utilise : cela évite le problème « N+1 ». `NombreParLibelle` laisse la base faire le comptage par entreprise, sans charger les stages en mémoire.

## 7. Classes de sécurité

![Sécurité](classes-securite.svg)

**Ce qu'il représente.** Les classes de l'application qui se branchent sur Spring Security.

**Pourquoi cette conception.** Les deux chaînes de filtres partagent la même session, mais refusent l'accès différemment : une page redirige vers la connexion, l'API répond 401 ou 403 en JSON. `UtilisateurConnecte` garde en session l'identifiant et le rôle, jamais le mot de passe.

## 8. Déploiement

![Diagramme de déploiement](deploiement.svg)

**Ce qu'il représente.** Les deux conteneurs lancés par Docker Compose, leurs échanges, le volume et la configuration.

**Pourquoi cette conception.** Un conteneur par responsabilité : on peut reconstruire l'application sans toucher à la base. Le volume conserve les données quand les conteneurs sont recréés. L'application attend que MySQL soit prêt, et pas seulement démarré. Les mots de passe restent dans `.env`, hors du dépôt et hors de l'image.

## 9. Séquence SSR : ajouter une recommandation

![Séquence SSR](sequence-ssr.svg)

**Ce qu'il représente.** L'envoi d'un formulaire par un encadrant, avec les trois issues possibles : saisie invalide, stage d'un autre enseignant, succès.

**Pourquoi cette conception.** Le serveur construit la page entière. Après un succès, il redirige au lieu d'afficher directement la page : actualiser le navigateur ne renvoie donc pas le formulaire une seconde fois. Le rôle est vérifié avant le contrôleur, et le propriétaire dans le service.

## 10. Séquence CSR : déclarer un avancement

![Séquence CSR](sequence-csr.svg)

**Ce qu'il représente.** La même logique côté étudiant : le navigateur échange du JSON avec l'API et met la page à jour lui-même.

**Pourquoi cette conception.** Seules les données circulent et la page n'est pas rechargée. Après chaque écriture, l'interface relit les données du serveur au lieu de deviner le nouvel état. Tous les appels passent par `api.js`, qui ajoute le jeton CSRF et traite la session expirée à un seul endroit.
