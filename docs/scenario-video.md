# Scénario de la vidéo

Une même histoire relie les trois rôles : l'administratrice prépare un stage, l'étudiant déclare son travail, l'enseignant le valide, puis l'étudiant voit le résultat.

Durée visée : environ dix minutes. Le sujet n'impose pas de durée : [À COMPLÉTER : durée demandée par l'enseignant, s'il y en a une].

## Préparation

1. Mettre `SPRING_PROFILES_ACTIVE=dev` dans `.env`, puis lancer `docker compose up --build -d`.
2. Attendre les deux services `healthy` avec `docker compose ps`.
3. Ouvrir trois fenêtres séparées, une par rôle. Deux fenêtres privées du même navigateur partagent leur session : utiliser plutôt trois navigateurs ou trois profils.
4. Agrandir le texte du navigateur et du terminal, fermer les notifications et ne jamais montrer le fichier `.env`.
5. Répéter une fois le parcours complet.

Le parcours modifie les données. Pour retrouver l'état de départ avant l'enregistrement, on peut lancer `docker compose down -v`, puis redémarrer. **Attention : `-v` efface définitivement toutes les données de la base.**

| Rôle | Compte | Mot de passe |
|---|---|---|
| Administratrice | `admin@demo.test` | `demo1234` |
| Étudiant | `amine.jaziri@demo.test` | `demo1234` |
| Enseignant | `sami.trabelsi@demo.test` | `demo1234` |

Le navigateur bloque lui-même un champ vide ou un pourcentage supérieur à 100. Pour montrer la validation du serveur, utiliser exactement les saisies indiquées dans les tableaux.

## 1. Introduction (1 min)

Voix : [À COMPLÉTER : prénom]

| À l'écran | À dire |
|---|---|
| Page de connexion | Le nom du projet, les membres de l'équipe et le rôle de chacun |
| Diagramme de paquetages | « Les pages Thymeleaf et l'API REST utilisent les mêmes services. Une règle n'est écrite qu'une fois. » |
| `docker compose ps` | « Une commande lance l'application et MySQL. » |

## 2. Parcours administrateur, en SSR (3 min)

Voix : [À COMPLÉTER : prénom, étudiant 1]

| Étape | À faire | À montrer | N° |
|---|---|---|---|
| 1 | Se connecter avec `admin@demo.test` | L'accueil signale un étudiant sans encadrant et un étudiant sans stage | |
| 2 | **Entreprises**, « Ajouter une entreprise » : saisir le nom déjà utilisé `Medina Logiciels`, un secteur et une ville, puis enregistrer | L'erreur près du champ « Nom » et la saisie conservée | F2 |
| 3 | Changer le nom et enregistrer | Le message de succès et la nouvelle ligne | F2 |
| 4 | **Étudiants** : montrer la liste, puis « Affecter » sur la ligne d'Ines Chaabane | Choisir Sami Trabelsi ; l'encadrant apparaît dans la liste | F1, F3 |
| 5 | **Étudiants** : supprimer Amine Jaziri et confirmer | Le refus, avec sa raison : il a un stage | F1 |
| 6 | **Enseignants** : montrer la liste et le bouton « Désactiver », sans cliquer | La même gestion pour les enseignants | F1 |
| 7 | **Stages**, « Créer un stage » pour Ines, dans la nouvelle entreprise | Le stage « Planifié » et ses cinq étapes | F4 |
| 8 | « Démarrer le stage » | Le statut « En cours » | F4 |
| 9 | **Statistiques** | Les indicateurs à jour, chargés par `fetch` | F4 |

À dire à l'étape 9 : « Cette page est en CSR : le navigateur reçoit du JSON et construit le tableau. »

## 3. Parcours étudiant, en CSR (2 min 30)

Voix : [À COMPLÉTER : prénom, étudiant 2]

| Étape | À faire | À montrer | N° |
|---|---|---|---|
| 1 | Se connecter avec `amine.jaziri@demo.test`, outils de développement ouverts sur l'onglet Réseau | Les appels à `/api/etudiant/…` et leurs réponses JSON | F9 |
| 2 | Parcourir la page | Le sujet, l'entreprise, l'encadrant, les étapes et les réunions | F9 |
| 3 | **Mon avancement** : étape « Réalisation », 100 %, un simple espace dans « Travail réalisé », « Déclarer » | La réponse 400 dans l'onglet Réseau et le message près du champ | F10 |
| 4 | Écrire une vraie description et envoyer de nouveau | Le tableau se met à jour sans rechargement | F10 |
| 5 | **Déposer un livrable** avec le lien `javascript:alert(1)` | Le lien refusé | F11 |
| 6 | Corriger avec un lien `https://…`, puis « Déposer » | Le livrable dans la liste | F11 |
| 7 | **Observations de mon encadrant** | La recommandation déjà reçue | F12 |

## 4. Parcours enseignant, en SSR (2 min)

Voix : [À COMPLÉTER : prénom, étudiant 1]

| Étape | À faire | À montrer | N° |
|---|---|---|---|
| 1 | Se connecter avec `sami.trabelsi@demo.test` | Seulement ses étudiants : Amine, Rami et maintenant Ines | F5 |
| 2 | Ouvrir le dossier d'Amine | La déclaration à 100 % et le livrable déposés à l'instant | F5 |
| 3 | « Valider » l'étape « Réalisation » et confirmer | La progression passe de 40 % à 60 % | F8 |
| 4 | Ajouter une recommandation | Le message de succès | F7 |
| 5 | « Planifier une réunion », remplir et enregistrer | La réunion dans le dossier | F6 |
| 6 | Revenir dans la fenêtre d'Amine et actualiser | L'étape validée, la recommandation et la réunion | F9, F12 |

## 5. Sécurité, tests et déploiement (1 min 30)

Voix : [À COMPLÉTER : prénom, étudiant 3]

| À faire | À dire |
|---|---|
| Avec Amine, ouvrir `/admin` | « Son rôle ne le permet pas : page 403. » |
| Dans une fenêtre sans connexion, ouvrir `/api/etudiant/stage` | « L'API répond 401 en JSON, sans redirection. » |
| Avec Sami, ouvrir le dossier d'une étudiante de Leila : `/enseignant/stages/2` | « Il est enseignant, mais ce stage n'est pas celui d'un de ses étudiants. » |
| Montrer le résultat de `./mvnw clean verify` | « Les tests couvrent les règles, la base, les pages et l'API. » Lire le nombre affiché à l'écran |
| Montrer `Dockerfile` et `compose.yaml` | « L'image finale ne contient que l'application et Java. L'application attend que MySQL soit prêt. » |

## 6. Conclusion (30 s)

| À l'écran | À dire |
|---|---|
| Les branches et les Pull Requests sur GitHub | [À COMPLÉTER : organisation réelle de l'équipe] |
| Page d'accueil | Une force du projet, une limite et une évolution possible |

## Vérifications avant la remise

- [ ] Les douze fonctionnalités, de F1 à F12, apparaissent dans la vidéo.
- [ ] Chaque membre de l'équipe parle.
- [ ] Le son est clair et le texte est lisible en plein écran.
- [ ] Aucun mot de passe réel n'apparaît.
- [ ] Le lien de la vidéo est dans le rapport et s'ouvre sans compte particulier.
