import { appeler, ErreurApi } from './api.js';
import { confirmer } from './confirmation.js';
import {
	afficherApresChargement, creer, date, dateHeure, etat, lienOuTexte, progression, remplirListe, trouver,
} from './dom.js';

const formulaireAvancement = trouver('formulaire-avancement');
const formulaireLivrable = trouver('formulaire-livrable');

let livrableModifie = null;

async function charger() {
	let stage;
	try {
		stage = await appeler('/stage');
	} catch (erreur) {
		if (erreur instanceof ErreurApi && erreur.statut === 404) {
			afficherSansStage(erreur.message);
			return;
		}
		throw erreur;
	}
	const [avancements, observations, livrables, reunions] = await Promise.all(
		['/avancements', '/observations', '/livrables', '/reunions'].map((chemin) => appeler(chemin)));

	const enCours = stage.statut === 'EN_COURS';
	trouver('sans-stage').hidden = true;
	trouver('stage').hidden = false;
	trouver('suivi-fige').hidden = enCours;
	afficherInformations(stage);
	afficherProchaineAction(stage.etapes, reunions, enCours);
	afficherEtapes(stage.etapes, enCours);
	afficherAvancements(avancements);
	afficherObservations(observations);
	afficherLivrables(livrables, enCours);
	afficherReunions(reunions);
}

function afficherSansStage(message) {
	trouver('sans-stage').textContent = `${message} Contactez l'administration pédagogique.`;
	trouver('sans-stage').hidden = false;
	trouver('stage').hidden = true;
}

function afficherInformations(stage) {
	const { etudiant, entreprise } = stage;
	const contact = (nom, email) => (nom || email ? [nom, nom && email ? creer('br') : null, email] : ['Non renseigné']);
	const lignes = [
		['Statut', etat(stage.statut, stage.libelleStatut)],
		['Étapes validées', progression(stage.progression)],
		['Période', `Du ${date(stage.dateDebut)} au ${date(stage.dateFin)}`],
		['Entreprise', `${entreprise.nom}, ${entreprise.ville}`],
		['Tuteur en entreprise', ...contact(stage.nomTuteur, stage.emailTuteur)],
		['Encadrant', ...(etudiant.nomEncadrant ? contact(etudiant.nomEncadrant, etudiant.emailEncadrant) : ['Non affecté'])],
	];
	trouver('sujet').textContent = stage.sujet;
	trouver('informations').replaceChildren(
		...lignes.map(([titre, ...valeur]) => creer('div', {}, creer('dt', {}, titre), creer('dd', {}, ...valeur))));
	if (stage.description) {
		trouver('informations').append(creer('div', { class: 'large' }, creer('dt', {}, 'Description'),
			creer('dd', { class: 'texte-long' }, stage.description)));
	}
}

/** CSR : le navigateur déduit ce que l'étudiant doit faire à partir des données déjà reçues de l'API. */
function afficherProchaineAction(etapes, reunions, enCours) {
	const restantes = etapes.filter((etape) => etape.statut !== 'VALIDEE');
	const suivante = restantes.find((etape) => etape.avancement < 100);
	const declarees = restantes.filter((etape) => etape.avancement === 100).length;
	const reunion = reunions
		.filter((candidate) => candidate.statut === 'PLANIFIEE' && new Date(candidate.dateHeure) > new Date())
		.sort((a, b) => a.dateHeure.localeCompare(b.dateHeure))[0];

	const messages = [];
	if (suivante) {
		messages.push(suivante.avancement === 0
			? `Commencer l'étape « ${suivante.libelle} ».`
			: `Terminer l'étape « ${suivante.libelle} » : ${suivante.avancement} % déclarés.`);
	}
	if (declarees > 0) {
		messages.push(declarees === 1
			? '1 étape attend la validation de votre encadrant.'
			: `${declarees} étapes attendent la validation de votre encadrant.`);
	}
	if (restantes.length === 0) {
		messages.push('Toutes vos étapes sont validées.');
	}
	if (reunion) {
		messages.push(`Prochaine réunion : le ${dateHeure(reunion.dateHeure)}, ${reunion.ordreDuJour}`);
	}
	const bloc = trouver('prochaine-action');
	bloc.hidden = !enCours;
	bloc.querySelector('ul').replaceChildren(
		...messages.map((message) => creer('li', { class: 'a-traiter' }, creer('p', {}, message))));
}

function afficherEtapes(etapes, enCours) {
	trouver('etapes').replaceChildren(...etapes.map((etape) => creer('li', { class: etape.statut, style: `--niveau: ${etape.avancement}%` },
		creer('h3', {}, `${etape.ordre}. ${etape.libelle}`),
		creer('div', { class: 'detail' },
			etat(etape.statut, etape.libelleStatut),
			progression(etape.avancement),
			etape.dateValidation
				? creer('p', { class: 'secondaire' }, `Validée le ${date(etape.dateValidation)}`) : null))));

	const ouvertes = etapes.filter((etape) => etape.statut !== 'VALIDEE');
	formulaireAvancement.hidden = !enCours || ouvertes.length === 0;
	formulaireAvancement.elements.etape.replaceChildren(
		...ouvertes.map((etape) => creer('option', { value: etape.id }, etape.libelle)));
}

function afficherAvancements(avancements) {
	remplirListe(trouver('avancements'), avancements, (declaration) => creer('li', {},
		creer('h3', {}, `${declaration.etape} : ${declaration.pourcentage} %`),
		creer('p', { class: 'texte-long' }, declaration.description),
		creer('p', { class: 'secondaire' }, `Le ${dateHeure(declaration.dateDeclaration)}`)),
	'Aucune déclaration pour le moment.');
}

function afficherObservations(observations) {
	remplirListe(trouver('observations'), observations, (observation) => creer('li', {},
		etat(observation.type, observation.libelleType),
		creer('p', { class: 'texte-long' }, observation.contenu),
		creer('p', { class: 'secondaire' }, `${observation.auteur}, le ${dateHeure(observation.dateCreation)}`)),
	'Aucune observation pour le moment.');
}

function afficherReunions(reunions) {
	remplirListe(trouver('reunions'), reunions, (reunion) => creer('li', {},
		creer('h3', {}, `${dateHeure(reunion.dateHeure)} `, etat(reunion.statut, reunion.libelleStatut)),
		creer('p', {}, reunion.ordreDuJour),
		creer('p', { class: 'secondaire' }, lienOuTexte(reunion.lieu)),
		reunion.compteRendu ? creer('p', { class: 'texte-long' }, `Compte rendu : ${reunion.compteRendu}`) : null),
	'Aucune réunion pour le moment.');
}

function afficherLivrables(livrables, enCours) {
	formulaireLivrable.hidden = !enCours;
	remplirListe(trouver('livrables'), livrables, (livrable) => creer('li', {},
		creer('h3', {}, livrable.titre),
		livrable.description ? creer('p', { class: 'texte-long' }, livrable.description) : null,
		livrable.url ? creer('p', {}, lienOuTexte(livrable.url)) : null,
		creer('p', { class: 'secondaire' }, `Déposé le ${dateHeure(livrable.dateDepot)}`),
		enCours ? creer('div', { class: 'actions' },
			creer('button', { type: 'button', class: 'bouton discret', 'aria-label': `Modifier ${livrable.titre}`,
				onclick: () => commencerModification(livrable) }, 'Modifier'),
			creer('button', { type: 'button', class: 'bouton danger', 'aria-label': `Supprimer ${livrable.titre}`,
				onclick: () => supprimerLivrable(livrable) }, 'Supprimer')) : null),
	'Aucun livrable déposé pour le moment.');
}

// --- Formulaires ---

function afficherRetour(formulaire, message, reussite) {
	const retour = document.querySelector(`[data-retour="${formulaire.id}"]`);
	retour.className = `message ${reussite ? 'succes' : 'erreur'}`;
	retour.textContent = message;
}

function afficherErreurs(formulaire, champs = {}) {
	for (const zone of formulaire.querySelectorAll('[data-erreur]')) {
		zone.textContent = champs[zone.dataset.erreur] ?? '';
		formulaire.elements[zone.dataset.erreur]?.setAttribute('aria-invalid', String(Boolean(zone.textContent)));
	}
	formulaire.querySelector('[aria-invalid="true"]')?.focus();
}

/** Envoie la demande, puis recharge les données : la page montre toujours l'état réel du serveur. */
async function executer(formulaire, demande, succes) {
	const boutons = [...formulaire.querySelectorAll('button')];
	boutons.forEach((bouton) => { bouton.disabled = true; });
	afficherErreurs(formulaire);
	try {
		await demande();
	} catch (erreur) {
		afficherRetour(formulaire, erreur.message, false);
		afficherErreurs(formulaire, erreur.champs);
		return;
	} finally {
		boutons.forEach((bouton) => { bouton.disabled = false; });
	}
	afficherRetour(formulaire, succes, true);
	await afficherApresChargement(charger);
}

formulaireAvancement.addEventListener('submit', (evenement) => {
	evenement.preventDefault();
	const { etape, pourcentage, description } = formulaireAvancement.elements;
	executer(formulaireAvancement, async () => {
		await appeler(`/etapes/${etape.value}/avancements`, 'POST',
			{ pourcentage: pourcentage.value, description: description.value });
		formulaireAvancement.reset();
	}, 'Avancement déclaré.');
});

formulaireLivrable.addEventListener('submit', (evenement) => {
	evenement.preventDefault();
	const { titre, description, url } = formulaireLivrable.elements;
	const corps = { titre: titre.value, description: description.value, url: url.value.trim() };
	const modifie = livrableModifie;
	executer(formulaireLivrable, async () => {
		await (modifie ? appeler(`/livrables/${modifie}`, 'PUT', corps) : appeler('/livrables', 'POST', corps));
		terminerModification();
	}, modifie ? 'Livrable modifié.' : 'Livrable déposé.');
});

async function supprimerLivrable(livrable) {
	if (!await confirmer(`Supprimer définitivement « ${livrable.titre} » ?`)) {
		return;
	}
	executer(formulaireLivrable, async () => {
		await appeler(`/livrables/${livrable.id}`, 'DELETE');
		if (livrableModifie === livrable.id) {
			terminerModification();
		}
	}, 'Livrable supprimé.');
}

function commencerModification(livrable) {
	const { titre, description, url } = formulaireLivrable.elements;
	livrableModifie = livrable.id;
	titre.value = livrable.titre;
	description.value = livrable.description ?? '';
	url.value = livrable.url ?? '';
	afficherErreurs(formulaireLivrable);
	afficherModeLivrable('Modifier le livrable', 'Enregistrer');
	titre.focus();
}

function terminerModification() {
	livrableModifie = null;
	formulaireLivrable.reset();
	afficherErreurs(formulaireLivrable);
	afficherModeLivrable('Déposer un livrable', 'Déposer');
}

function afficherModeLivrable(titre, action) {
	trouver('titre-formulaire-livrable').textContent = titre;
	trouver('envoyer-livrable').textContent = action;
	trouver('annuler-livrable').hidden = livrableModifie === null;
}

trouver('annuler-livrable').addEventListener('click', terminerModification);

afficherApresChargement(charger);
