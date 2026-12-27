// Appels HTTP communs aux interfaces CSR. La page fournit l'adresse de l'API et le jeton CSRF dans les attributs data-*.
const reglages = document.getElementById('contenu-principal').dataset;

export class ErreurApi extends Error {
	constructor(statut, message, champs = {}) {
		super(message);
		this.statut = statut;
		this.champs = champs;
	}
}

export async function appeler(chemin, methode = 'GET', corps) {
	const entetes = { Accept: 'application/json, application/problem+json' };
	if (methode !== 'GET') {
		entetes[reglages.csrfEntete] = reglages.csrfJeton;
	}
	if (corps) {
		entetes['Content-Type'] = 'application/json';
	}

	let reponse;
	try {
		reponse = await fetch(reglages.api + chemin, {
			method: methode,
			headers: entetes,
			body: corps && JSON.stringify(corps),
		});
	} catch {
		throw new ErreurApi(0, 'Le serveur est injoignable. Vérifiez votre connexion, puis réessayez.');
	}

	if (reponse.status === 401) {
		window.location.assign(reglages.connexion);
		// La page est en train de changer : la promesse reste en attente pour ne pas afficher d'erreur entre-temps.
		return new Promise(() => {});
	}
	const contenu = reponse.status === 204 ? null : await reponse.json().catch(() => null);
	if (!reponse.ok) {
		throw new ErreurApi(reponse.status, contenu?.detail ?? 'Une erreur inattendue est survenue.', contenu?.erreurs);
	}
	return contenu;
}
