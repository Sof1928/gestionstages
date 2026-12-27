package tn.iit.gestionstages.controller.web;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

import tn.iit.gestionstages.exception.RegleMetierException;
import tn.iit.gestionstages.exception.RessourceIntrouvableException;

/**
 * Pages 404 et 409, avec le message métier. Spring Security produit les 403 et Spring Boot les autres erreurs, à partir
 * des mêmes modèles du dossier error/.
 */
@ControllerAdvice(basePackageClasses = ErreursWeb.class)
class ErreursWeb {

	@ExceptionHandler(RessourceIntrouvableException.class)
	@ResponseStatus(HttpStatus.NOT_FOUND)
	String introuvable(RessourceIntrouvableException exception, Model modele) {
		modele.addAttribute("detail", exception.getMessage());
		return "error/404";
	}

	@ExceptionHandler(RegleMetierException.class)
	@ResponseStatus(HttpStatus.CONFLICT)
	String conflit(RegleMetierException exception, Model modele) {
		modele.addAttribute("detail", exception.getMessage());
		return "error/409";
	}

	/** Deux requêtes simultanées peuvent passer les vérifications du service : la contrainte de la base tranche. */
	@ExceptionHandler(DataIntegrityViolationException.class)
	@ResponseStatus(HttpStatus.CONFLICT)
	String conflitEnBase() {
		return "error/409";
	}

}
