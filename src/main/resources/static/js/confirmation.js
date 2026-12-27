// Demande confirmation avant d'envoyer un formulaire marqué data-confirmation (suppression, fin de stage...).
document.addEventListener('submit', (evenement) => {
	const question = evenement.target.dataset.confirmation;
	if (question && !window.confirm(question)) {
		evenement.preventDefault();
	}
});
