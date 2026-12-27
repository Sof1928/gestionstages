# Décisions

Choix faits quand le sujet laissait plusieurs possibilités. Le sujet reste la référence.

| Sujet | Décision | Raison |
|---|---|---|
| Interface CSR | JavaScript natif, sans framework | Le sujet laisse le choix ; aucune étape de compilation ni dépendance supplémentaire |
| Pages CSR | Thymeleaf fournit la page vide, avec le menu et le jeton CSRF ; toutes les données viennent de l'API par `fetch` | Un seul gabarit et une seule session pour les deux interfaces |
| Jeton CSRF | Lu dans des attributs `data-*` de la page, renvoyé dans un en-tête | La protection par défaut de Spring Security reste inchangée |
| Session expirée en CSR | Sur une réponse 401, retour à `/connexion?expiree` | Même comportement que les pages SSR |
| Menu selon le rôle | Dépendance `thymeleaf-extras-springsecurity6`, à la version gérée par Spring Boot | Fonctionne aussi sur les pages d'erreur, sans code dans les contrôleurs |
| Règle non respectée en SSR | Dans un formulaire : message près du champ ou en tête, saisie conservée. Après un simple bouton : message après redirection | L'utilisateur reste là où il peut corriger |
| Page 409 | Affichée quand aucun formulaire ne peut porter le message, par exemple si deux requêtes simultanées violent une contrainte de la base | Aucune trace technique n'est montrée |
| Autres erreurs 4xx en SSR | Page commune `error/4xx.html` | Une adresse comme `/admin/etudiants/abc` donne une page claire (400) |
| Adresse inconnue sous `/api/**` | Contrôleur dédié qui répond 404 en `ProblemDetail` | Sinon Spring Boot utiliserait un autre format JSON, ou une page HTML |
| Langue | Locale fixée à `fr`, messages dans `messages.properties` | Les messages ne dépendent pas du navigateur |
| Suppression | Confirmation en JavaScript avant l'envoi ; le serveur vérifie toujours les règles | Une suppression refusée explique pourquoi et propose de désactiver le compte |
| Affectation d'un encadrant | Page dédiée, accessible depuis la liste des étudiants et le dossier du stage | L'encadrant est lié à l'étudiant dans le modèle, pas au stage |
| Réunions côté étudiant | Consultation seule, dans l'API et sur sa page | Le service existait déjà et l'information lui est utile ; leur gestion reste à l'encadrant |
| Tableau de bord | Barres horizontales d'une seule couleur, dans un tableau avec les valeurs | Lisible sans la couleur et par un lecteur d'écran |
| Port de MySQL | 3308, ouvert seulement sur la machine locale | C'est la valeur déjà prévue dans `application.properties` |
| Profil `dev` | Vide par défaut dans Compose, à activer dans `.env` | Le mot de passe de démonstration est public |
| Version de Java | 21, dans `pom.xml` et dans l'image Docker | Pendant le développement, l'assistant « Java upgrade » de VS Code a passé `java.version` à 25 (voir `.github/modernize/`). La valeur 21, demandée pour ce projet, a été rétablie |
| Longueur du rapport | Captures, tableau des tests et diagramme de sécurité en annexe | Le sujet demande 15 à 20 pages hors annexes. Mesure faite en A4, Calibri 11, diagrammes limités à 10 cm de haut : 20 pages |
| Plan Git | Trois branches, quatre Pull Requests | Docker et la documentation décrivent l'application complète : ils arrivent en dernier, sur `feature/metier-jpa` |
| Schéma de la base | `ddl-auto=update` conservé | Suffisant pour ce projet ; un outil de migration serait préférable en production |

## Modifications du code existant

Aucune règle de gestion n'a changé. Les services, les entités, les repositories et les tests d'origine sont intacts.

- Mappers : ajout de `versFormulaire`, qui préremplit les pages de modification.
- DTO : ajout de `AffectationFormulaire`.
- `connexion.html` : même formulaire, dans le gabarit commun.
- `application.properties` : langue et formats de date ajoutés.
- `pom.xml` : dépendance `thymeleaf-extras-springsecurity6`.

## Limites connues

- Un compte désactivé ou supprimé garde sa session ouverte jusqu'à son expiration ou sa déconnexion. Il ne peut plus se reconnecter ensuite.
- Les listes ne sont pas paginées.
- Le JavaScript n'a pas de test automatisé dans Maven : les tests couvrent l'API et les pages qui le chargent.
