package tn.iit.gestionstages.controller.api;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import tn.iit.gestionstages.dto.StatistiquesDto;
import tn.iit.gestionstages.service.StatistiquesService;

@RestController
@RequestMapping("/api/admin")
public class AdminApiController {

	private final StatistiquesService statistiques;

	AdminApiController(StatistiquesService statistiques) {
		this.statistiques = statistiques;
	}

	@GetMapping("/statistiques")
	StatistiquesDto statistiques() {
		return statistiques.calculer();
	}

}
