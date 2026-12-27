package tn.iit.gestionstages.controller.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** Sert la page vide de l'interface CSR : ses données viennent uniquement de /api/etudiant. */
@Controller
public class EtudiantController {

	@GetMapping("/etudiant")
	String stage() {
		return "etudiant/stage";
	}

}
