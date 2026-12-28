// Sur petit écran, les onglets défilent : l'onglet de la page affichée est toujours visible.
const menu = document.querySelector('.menu ul');
const actif = menu?.querySelector('[aria-current]');

if (actif) {
	menu.scrollLeft = actif.offsetLeft - (menu.clientWidth - actif.offsetWidth) / 2;
}
