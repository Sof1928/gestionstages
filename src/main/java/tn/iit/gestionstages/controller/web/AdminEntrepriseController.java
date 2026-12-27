package tn.iit.gestionstages.controller.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import tn.iit.gestionstages.dto.EntrepriseFormulaire;
import tn.iit.gestionstages.mapper.EntrepriseMapper;
import tn.iit.gestionstages.service.EntrepriseService;

@Controller
@RequestMapping("/admin/entreprises")
public class AdminEntrepriseController {

	private static final String RETOUR_LISTE = "redirect:/admin/entreprises";

	private static final String FORMULAIRE = "admin/entreprises/formulaire";

	private final EntrepriseService entreprises;

	AdminEntrepriseController(EntrepriseService entreprises) {
		this.entreprises = entreprises;
	}

	@GetMapping
	String lister(Model modele) {
		modele.addAttribute("entreprises", entreprises.lister());
		return "admin/entreprises/liste";
	}

	@GetMapping("/nouvelle")
	String nouvelle(@ModelAttribute("formulaire") EntrepriseFormulaire formulaire) {
		return FORMULAIRE;
	}

	@PostMapping
	String creer(@Valid @ModelAttribute("formulaire") EntrepriseFormulaire formulaire, BindingResult erreurs,
			RedirectAttributes redirection) {
		if (!Actions.enregistrer(erreurs, () -> entreprises.creer(formulaire))) {
			return FORMULAIRE;
		}
		redirection.addFlashAttribute("succes", "Entreprise ajoutée.");
		return RETOUR_LISTE;
	}

	@GetMapping("/{id}/modifier")
	String modifier(@PathVariable Long id, Model modele) {
		modele.addAttribute("formulaire", EntrepriseMapper.versFormulaire(entreprises.consulter(id)));
		return FORMULAIRE;
	}

	@PostMapping("/{id}")
	String enregistrer(@PathVariable Long id, @Valid @ModelAttribute("formulaire") EntrepriseFormulaire formulaire,
			BindingResult erreurs, RedirectAttributes redirection) {
		if (!Actions.enregistrer(erreurs, () -> entreprises.modifier(id, formulaire))) {
			return FORMULAIRE;
		}
		redirection.addFlashAttribute("succes", "Entreprise modifiée.");
		return RETOUR_LISTE;
	}

	@PostMapping("/{id}/supprimer")
	String supprimer(@PathVariable Long id, RedirectAttributes redirection) {
		Actions.executer(redirection, "Entreprise supprimée.", () -> entreprises.supprimer(id));
		return RETOUR_LISTE;
	}

}
