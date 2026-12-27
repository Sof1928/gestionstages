package tn.iit.gestionstages.controller.api;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import tn.iit.gestionstages.exception.RessourceIntrouvableException;

/** Reçoit les adresses de l'API sans contrôleur : leur 404 est ainsi un ProblemDetail, et non une page HTML. */
@RestController
class RouteInconnueController {

	@RequestMapping("/api/**")
	void refuser() {
		throw new RessourceIntrouvableException("Cette adresse n'existe pas.");
	}

}
