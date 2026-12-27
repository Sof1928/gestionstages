package tn.iit.gestionstages.controller.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import tn.iit.gestionstages.service.StatistiquesService;

@Controller
@RequestMapping("/admin")
public class AdminController {

	private final StatistiquesService statistiques;

	AdminController(StatistiquesService statistiques) {
		this.statistiques = statistiques;
	}

	@GetMapping
	String accueil(Model modele) {
		modele.addAttribute("statistiques", statistiques.calculer());
		return "admin/accueil";
	}

	/** Page vide de l'interface CSR : ses données viennent de /api/admin/statistiques. */
	@GetMapping("/statistiques")
	String statistiques() {
		return "admin/statistiques";
	}

}
