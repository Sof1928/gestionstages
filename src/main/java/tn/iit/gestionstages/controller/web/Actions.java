package tn.iit.gestionstages.controller.web;

import org.springframework.validation.BindingResult;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import tn.iit.gestionstages.exception.ChampInvalideException;
import tn.iit.gestionstages.exception.RegleMetierException;

/** Transforme le résultat d'une action métier en message affichable, de la même façon sur toutes les pages. */
final class Actions {

	private Actions() {
	}

	/**
	 * Envoi d'un formulaire : une règle non respectée devient une erreur du formulaire, et la saisie est conservée.
	 * @return vrai si l'action a réussi
	 */
	static boolean enregistrer(BindingResult erreurs, Runnable action) {
		if (erreurs.hasErrors()) {
			return false;
		}
		try {
			action.run();
			return true;
		}
		catch (ChampInvalideException exception) {
			erreurs.rejectValue(exception.getChamp(), "regle", exception.getMessage());
		}
		catch (RegleMetierException exception) {
			erreurs.reject("regle", exception.getMessage());
		}
		return false;
	}

	/** Simple bouton : le résultat est affiché après la redirection. */
	static void executer(RedirectAttributes redirection, String succes, Runnable action) {
		try {
			action.run();
			redirection.addFlashAttribute("succes", succes);
		}
		catch (RegleMetierException exception) {
			redirection.addFlashAttribute("erreur", exception.getMessage());
		}
	}

}
