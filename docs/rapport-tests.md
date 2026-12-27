# Rapport de tests

| | |
|---|---|
| Date | 27 décembre 2026 |
| Tests automatisés | 210 tests, 0 échec, 0 ignoré |
| Tests dans l'application | 130 contrôles, 0 échec sur la version finale |
| Défauts trouvés et corrigés | 2 |

## Environnement

| Élément | Version |
|---|---|
| Système | Windows 11 |
| Docker | 28.3.2, Compose 2.39.1 |
| Application | Java 21.0.13.1, Spring Boot 4.2.1 |
| Base de données | MySQL 8.4.13 |
| Navigateur | Chrome 159, sans fenêtre visible, à 1280 et 375 pixels de large |
| Maven | Lancé avec le JDK 25.0.1 ; le projet cible Java 21 |

**Méthode.** L'application a été testée dans un projet Docker séparé, `gestionstages-test`, avec son propre volume. Un script pilote Chrome : il ouvre les pages, remplit les formulaires et clique sur les boutons. Il compare ensuite ce qui s'affiche avec le contenu de MySQL. Les captures d'écran des pages principales ont été relues.

## Fonctionnalités

| N° | Action | Attendu | Observé | Statut |
|---|---|---|---|---|
| F1 | Ajouter un étudiant, puis un enseignant | Visible dans la liste, peut se connecter | Les deux comptes apparaissent et arrivent sur leur page | Réussi |
| F1 | Les modifier sans changer le mot de passe | Nouvelles valeurs, ancien mot de passe valable | Nom et spécialité ou filière à jour, connexion réussie | Réussi |
| F1 | Les désactiver | Connexion refusée | Retour à `/connexion?erreur` | Réussi |
| F1 | Les supprimer | Confirmation, puis disparition | Annuler ne change rien ; confirmer les retire de la liste et de la base | Réussi |
| F2 | Ajouter, modifier et supprimer une entreprise | Liste à jour | Ville modifiée, puis entreprise absente de la base | Réussi |
| F2 | Supprimer une entreprise qui accueille des stages | Refus expliqué | « Cette entreprise accueille des stages : elle ne peut pas être supprimée. » | Réussi |
| F3 | Affecter Sami à Ines | Sami voit Ines | Ines apparaît dans la liste de Sami | Réussi |
| F3 | Changer pour Leila | Leila voit Ines, Sami ne la voit plus | Les deux listes sont à jour | Réussi |
| F4 | Créer, consulter et modifier un stage | Dossier complet avec cinq étapes | Sujet, dates, entreprise et tuteur corrects avant et après la modification | Réussi |
| F4 | Terminer un stage sans étape validée | Refus expliqué | « Toutes les étapes doivent être validées avant de terminer le stage. » | Réussi |
| F4 | Comparer les statistiques à la base | Valeurs identiques | 5 stages, 32 % d'étapes validées, 5 étudiants, 0 sans stage, 0 sans encadrant ; répartitions identiques | Réussi |
| F5 | Ouvrir la liste de chaque enseignant | Seulement ses étudiants | Sami : Amine et Rami. Leila : Omar et Yasmine | Réussi |
| F6 | Ajouter, modifier et supprimer une réunion | Page et base à jour | Date, salle, statut et compte rendu modifiés, puis réunion absente de la base | Réussi |
| F7 | Ajouter une observation et une recommandation | Type, texte et auteur affichés | Les deux apparaissent avec le nom de Leila Mansour | Réussi |
| F8 | Valider une étape déclarée à 100 % | Étape validée et datée | Seule cette étape propose « Valider » ; la progression passe de 0 à 20 % | Réussi |
| F9 | Consulter son stage | Informations, étapes et réunions | Tout est affiché, y compris la réunion ajoutée par l'encadrante | Réussi |
| F10 | Déclarer 60 % sur « Analyse et conception » | Page et base à jour | 60 % affiché sans rechargement, 60 en base ; l'étape validée n'est plus proposée | Réussi |
| F11 | Ajouter un livrable avec une information, puis un autre avec un lien | Les deux dans la liste | Le texte s'affiche, le lien `https` est cliquable | Réussi |
| F11 | Modifier, puis supprimer un livrable | Liste à jour | Nouveau titre affiché, puis livrable absent de la base | Réussi |
| F12 | Lire l'observation et la recommandation de F7 | Visibles par l'étudiante | Les deux textes, avec l'auteure et la date | Réussi |

## Contrôles transversaux

| N° | Action | Attendu | Observé | Statut |
|---|---|---|---|---|
| C1 | Mot de passe faux, compte inconnu | Même message d'erreur | « Email ou mot de passe incorrect, ou compte désactivé. » dans les deux cas | Réussi |
| C1 | Connexion, déconnexion, retour sur une page protégée | Retour à la connexion | `/connexion?deconnexion`, puis `/connexion` | Réussi |
| C2 | 30 essais sur les pages et l'API d'un autre rôle | 403 | 403 partout | Réussi |
| C2 | Un enseignant agit sur le stage d'un autre : 7 actions | 403, rien ne change | 403 partout, base identique | Réussi |
| C2 | Un étudiant modifie les données d'une autre par l'API : 3 actions | 403, rien ne change | 403 partout, base identique | Réussi |
| C3 | Appeler l'API sans connexion : 7 lectures, 1 écriture | 401 | 401 partout, en `ProblemDetail` pour les lectures | Réussi |
| C3 | Écrire sans jeton CSRF : API, formulaire, déconnexion | 403, rien en base | 403 partout, aucun ajout | Réussi |
| C4 | Envoyer neuf formulaires vides | Erreurs près des champs | Le navigateur bloque l'envoi des sept formulaires SSR. Quand on contourne ce blocage, le serveur signale chaque champ des neuf formulaires | Réussi |
| C4 | Date de fin avant la date de début | Message et saisie conservée | « La date de fin doit suivre la date de début. », base inchangée | Réussi |
| C4 | Avancement à 150 % | Message près du champ | « La valeur maximale est 100. » | Réussi |
| C4 | Livrable avec le lien `javascript:alert(1)` | Refus | « doit commencer par http:// ou https:// », rien en base | Réussi |
| C4 | Balises HTML dans une entreprise, une observation et un livrable | Affichées comme du texte | Texte visible, aucun code exécuté, en SSR et en CSR | Réussi |
| C5 | Adresse inconnue, ressources absentes | 404 | Page « Page introuvable » ; 404 pour les cinq ressources | Réussi |
| C5 | Étudiant sans stage | Message clair | « Aucun stage ne vous est attribué. Contactez l'administration pédagogique. » | Réussi |
| C5 | Listes vides pour les trois rôles, base vide comprise | Phrase explicative | Chaque liste vide est expliquée, statistiques comprises | Réussi |
| C5 | Démarrer sans le profil `dev` | Aucun compte de démonstration | Connexion refusée ; le premier administrateur vient de `ADMIN_EMAIL` | Réussi |
| C6 | Suivre tous les liens internes : 49 pages | Aucun lien mort | Aucun | Réussi |
| C6 | Lire la console du navigateur et les logs | Aucune erreur | Aucune erreur JavaScript, aucune erreur dans les logs de l'application. Voir la remarque ci-dessous | Réussi |
| C7 | Recréer les conteneurs avec `down`, puis `up -d` | Données conservées | Empreintes des onze tables identiques ; données visibles dans les pages | Réussi |

**Remarque sur C6.** Quand l'API répond par un refus, Chrome l'écrit dans sa console. C'est le cas pour les refus provoqués exprès, et aussi pour un étudiant sans stage : `/api/etudiant/stage` répond 404, et la page l'explique. Ce comportement est voulu.

## Défauts corrigés

| Défaut | Cause | Correction | Test ajouté |
|---|---|---|---|
| Dans le dossier vu par l'enseignant, le libellé « Contenu » n'était pas relié à sa zone de texte. Un clic sur le libellé ne la sélectionnait pas, et un lecteur d'écran ne l'annonçait pas | L'élément principal de la page et la zone de texte avaient le même identifiant, `contenu` | L'élément principal s'appelle `contenu-principal` sur toutes les pages | `ArriveeParRoleTest.chaqueIdentifiantEstUniqueDansSaPage` |
| Sans aucun étudiant, « Créer un stage » affichait « Tous les étudiants ont déjà un stage. » | Un seul message pour deux situations | « Aucun étudiant sans stage pour le moment. », exact dans les deux cas | `AdminStageControllerTest.sansAucunEtudiantLeMessageResteExact` |

Chaque test a d'abord échoué sur l'ancienne version, puis réussi après la correction. Après la première correction, tous les contrôles ont été rejoués sur une base neuve. Après la seconde, qui change une seule phrase, les tests automatisés et les contrôles sur la base vide ont été rejoués.

## Limites

- Les tests dans l'application ont été faits seulement avec Chrome. Firefox, Safari et un vrai téléphone n'ont pas été essayés.
- Aucun lecteur d'écran n'a été utilisé. Seuls les libellés et l'unicité des identifiants ont été contrôlés.
- La charge et les accès simultanés n'ont pas été mesurés.
- Le script qui pilote Chrome ne fait pas partie du dépôt : ces contrôles ne se relancent pas avec Maven.
- Avec le profil `dev`, le premier démarrage écrit un avertissement « Aucun administrateur ». Il est sans effet : le compte de démonstration est créé juste après.
