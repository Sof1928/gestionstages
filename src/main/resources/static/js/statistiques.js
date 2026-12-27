import { appeler } from './api.js';
import { afficherApresChargement, creer, trouver } from './dom.js';

function indicateur(libelle, valeur) {
	return creer('div', { class: 'carte indicateur' }, creer('dt', {}, libelle), creer('dd', {}, String(valeur)));
}

/** Barres horizontales à la même échelle, de 0 au nombre total de stages. Le tableau reste lisible sans les barres. */
function repartition(corps, lignes, total) {
	corps.replaceChildren(...lignes.map(({ libelle, nombre }) => {
		const part = total === 0 ? 0 : Math.round((nombre * 100) / total);
		const barre = creer('div', { class: 'barre', 'aria-hidden': 'true' });
		barre.style.width = `${part}%`;
		return creer('tr', {},
			creer('th', { scope: 'row' }, libelle),
			creer('td', { class: 'colonne-barre' }, barre),
			creer('td', { class: 'nombre' }, String(nombre)),
			creer('td', { class: 'nombre' }, `${part} %`));
	}));
}

async function charger() {
	const statistiques = await appeler('/statistiques');
	const total = statistiques.nombreStages;

	trouver('indicateurs').replaceChildren(
		indicateur('Stages', total),
		indicateur('Étapes validées, en moyenne', `${statistiques.progressionMoyenne} %`),
		indicateur('Étudiants', statistiques.nombreEtudiants),
		indicateur('Étudiants sans stage', statistiques.etudiantsSansStage),
		indicateur('Étudiants sans encadrant', statistiques.etudiantsSansEncadrant));
	trouver('aucun-stage').hidden = total > 0;
	trouver('repartitions').hidden = total === 0;
	repartition(trouver('par-statut'), statistiques.stagesParStatut, total);
	repartition(trouver('par-entreprise'), statistiques.stagesParEntreprise, total);
}

trouver('actualiser').addEventListener('click', () => afficherApresChargement(charger));

afficherApresChargement(charger);
