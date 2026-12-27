package tn.iit.gestionstages.controller.web;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import tn.iit.gestionstages.security.UtilisateurConnecte;

@Controller
public class AccueilController {

	@GetMapping("/connexion")
	String connexion(@AuthenticationPrincipal UtilisateurConnecte utilisateur) {
		return utilisateur == null ? "connexion" : "redirect:/";
	}

	@GetMapping("/")
	String accueil(@AuthenticationPrincipal UtilisateurConnecte utilisateur) {
		return switch (utilisateur.getRole()) {
			case ADMIN -> "redirect:/admin";
			case ENSEIGNANT -> "redirect:/enseignant/etudiants";
			case ETUDIANT -> "redirect:/etudiant";
		};
	}

}
