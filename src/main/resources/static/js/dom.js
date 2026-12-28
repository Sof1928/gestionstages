// Construction de la page. Les textes deviennent des nœuds de texte, jamais du HTML : ils sont donc toujours échappés.
export const trouver = (identifiant) => document.getElementById(identifiant);

export function creer(balise, attributs = {}, ...enfants) {
	const element = document.createElement(balise);
	for (const [nom, valeur] of Object.entries(attributs)) {
		if (nom.startsWith('on')) {
			element.addEventListener(nom.slice(2), valeur);
		} else {
			element.setAttribute(nom, valeur);
		}
	}
	element.append(...enfants.filter((enfant) => enfant !== null && enfant !== undefined));
	return element;
}

/** Remplit une liste, ou affiche le texte prévu quand elle est vide. */
export function remplirListe(conteneur, elements, versElement, texteVide) {
	conteneur.replaceChildren(...(elements.length
		? [creer('ul', { class: 'liste-suivi' }, ...elements.map(versElement))]
		: [creer('p', { class: 'secondaire' }, texteVide)]));
}

/** Seules les adresses http et https deviennent des liens ; toute autre valeur reste un simple texte. */
export function lienOuTexte(valeur) {
	if (!/^https?:\/\//i.test(valeur) || !URL.canParse(valeur)) {
		return document.createTextNode(valeur);
	}
	return creer('a', { href: valeur, target: '_blank', rel: 'noopener noreferrer' }, valeur);
}

export const etat = (code, libelle) => creer('span', { class: `etat ${code}` }, libelle);

export function progression(valeur) {
	const barre = creer('progress', { max: 100, value: valeur, 'aria-label': 'Progression' });
	return creer('span', { class: 'progression' }, barre, creer('span', { class: 'nombre' }, `${valeur} %`));
}

/** « 2027-02-01 » devient « 01/02/2027 », comme dans les pages rendues par le serveur. */
export const date = (texte) => texte.slice(0, 10).split('-').reverse().join('/');

export const dateHeure = (texte) => `${date(texte)} à ${texte.slice(11, 16)}`;

/** Charge la page : message d'attente, puis contenu, ou erreur avec un bouton pour réessayer. */
export async function afficherApresChargement(charger) {
	const [attente, erreur, contenu] = ['chargement', 'erreur', 'donnees'].map(trouver);
	attente.hidden = false;
	erreur.hidden = true;
	try {
		await charger();
		contenu.hidden = false;
	} catch (exception) {
		erreur.querySelector('p').textContent = exception.message;
		erreur.querySelector('button').onclick = () => afficherApresChargement(charger);
		contenu.hidden = true;
		erreur.hidden = false;
	} finally {
		attente.hidden = true;
	}
}
