package tn.iit.gestionstages.controller.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import jakarta.validation.groups.Default;
import tn.iit.gestionstages.dto.Creation;
import tn.iit.gestionstages.dto.EnseignantFormulaire;
import tn.iit.gestionstages.mapper.EnseignantMapper;
import tn.iit.gestionstages.service.EnseignantService;

@Controller
@RequestMapping("/admin/enseignants")
public class AdminEnseignantController {

	private static final String RETOUR_LISTE = "redirect:/admin/enseignants";

	private static final String FORMULAIRE = "admin/enseignants/formulaire";

	private final EnseignantService enseignants;

	AdminEnseignantController(EnseignantService enseignants) {
		this.enseignants = enseignants;
	}

	@GetMapping
	String lister(Model modele) {
		modele.addAttribute("enseignants", enseignants.lister());
		return "admin/enseignants/liste";
	}

	@GetMapping("/nouveau")
	String nouveau(@ModelAttribute("formulaire") EnseignantFormulaire formulaire) {
		return FORMULAIRE;
	}

	@PostMapping
	String creer(
			@Validated({ Default.class, Creation.class }) @ModelAttribute("formulaire") EnseignantFormulaire formulaire,
			BindingResult erreurs, RedirectAttributes redirection) {
		if (!Actions.enregistrer(erreurs, () -> enseignants.creer(formulaire))) {
			return FORMULAIRE;
		}
		redirection.addFlashAttribute("succes", "Enseignant ajouté.");
		return RETOUR_LISTE;
	}

	@GetMapping("/{id}/modifier")
	String modifier(@PathVariable Long id, Model modele) {
		modele.addAttribute("formulaire", EnseignantMapper.versFormulaire(enseignants.consulter(id)));
		return FORMULAIRE;
	}

	@PostMapping("/{id}")
	String enregistrer(@PathVariable Long id, @Valid @ModelAttribute("formulaire") EnseignantFormulaire formulaire,
			BindingResult erreurs, RedirectAttributes redirection) {
		if (!Actions.enregistrer(erreurs, () -> enseignants.modifier(id, formulaire))) {
			return FORMULAIRE;
		}
		redirection.addFlashAttribute("succes", "Enseignant modifié.");
		return RETOUR_LISTE;
	}

	@PostMapping("/{id}/activation")
	String changerActivation(@PathVariable Long id, @RequestParam boolean actif, RedirectAttributes redirection) {
		Actions.executer(redirection, actif ? "Compte activé." : "Compte désactivé.",
				() -> enseignants.changerActivation(id, actif));
		return RETOUR_LISTE;
	}

	@PostMapping("/{id}/supprimer")
	String supprimer(@PathVariable Long id, RedirectAttributes redirection) {
		Actions.executer(redirection, "Enseignant supprimé.", () -> enseignants.supprimer(id));
		return RETOUR_LISTE;
	}

}
