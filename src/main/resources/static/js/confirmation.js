import { creer } from './dom.js';

/** Pose une question dans une fenêtre ; la promesse vaut vrai seulement si l'utilisateur confirme. */
export function confirmer(question) {
	return new Promise((repondre) => {
		const fenetre = creer('dialog', { class: 'confirmation', 'aria-labelledby': 'question-confirmation' },
			creer('p', { id: 'question-confirmation' }, question),
			creer('form', { method: 'dialog', class: 'actions' },
				creer('button', { class: 'bouton discret', value: '' }, 'Annuler'),
				creer('button', { class: 'bouton', value: 'oui' }, 'Confirmer')));
		fenetre.addEventListener('close', () => {
			fenetre.remove();
			repondre(fenetre.returnValue === 'oui');
		});
		document.body.append(fenetre);
		fenetre.showModal();
	});
}

// Demande confirmation avant d'envoyer un formulaire marqué data-confirmation (suppression, fin de stage...).
document.addEventListener('submit', async (evenement) => {
	const formulaire = evenement.target;
	const question = formulaire.dataset.confirmation;
	if (!question) {
		return;
	}
	evenement.preventDefault();
	if (await confirmer(question)) {
		// submit() ne déclenche pas de nouvel événement « submit » : la question n'est pas reposée.
		formulaire.submit();
	}
});
