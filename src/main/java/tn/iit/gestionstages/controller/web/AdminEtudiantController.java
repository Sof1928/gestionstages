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
import tn.iit.gestionstages.dto.AffectationFormulaire;
import tn.iit.gestionstages.dto.Creation;
import tn.iit.gestionstages.dto.EtudiantFormulaire;
import tn.iit.gestionstages.mapper.EtudiantMapper;
import tn.iit.gestionstages.service.EnseignantService;
import tn.iit.gestionstages.service.EtudiantService;

@Controller
@RequestMapping("/admin/etudiants")
public class AdminEtudiantController {

	private static final String RETOUR_LISTE = "redirect:/admin/etudiants";

	private static final String FORMULAIRE = "admin/etudiants/formulaire";

	private final EtudiantService etudiants;

	private final EnseignantService enseignants;

	AdminEtudiantController(EtudiantService etudiants, EnseignantService enseignants) {
		this.etudiants = etudiants;
		this.enseignants = enseignants;
	}

	@GetMapping
	String lister(Model modele) {
		modele.addAttribute("etudiants", etudiants.lister());
		return "admin/etudiants/liste";
	}

	@GetMapping("/nouveau")
	String nouveau(@ModelAttribute("formulaire") EtudiantFormulaire formulaire) {
		return FORMULAIRE;
	}

	@PostMapping
	String creer(
			@Validated({ Default.class, Creation.class }) @ModelAttribute("formulaire") EtudiantFormulaire formulaire,
			BindingResult erreurs, RedirectAttributes redirection) {
		if (!Actions.enregistrer(erreurs, () -> etudiants.creer(formulaire))) {
			return FORMULAIRE;
		}
		redirection.addFlashAttribute("succes", "Étudiant ajouté.");
		return RETOUR_LISTE;
	}

	@GetMapping("/{id}/modifier")
	String modifier(@PathVariable Long id, Model modele) {
		modele.addAttribute("formulaire", EtudiantMapper.versFormulaire(etudiants.consulter(id)));
		return FORMULAIRE;
	}

	@PostMapping("/{id}")
	String enregistrer(@PathVariable Long id, @Valid @ModelAttribute("formulaire") EtudiantFormulaire formulaire,
			BindingResult erreurs, RedirectAttributes redirection) {
		if (!Actions.enregistrer(erreurs, () -> etudiants.modifier(id, formulaire))) {
			return FORMULAIRE;
		}
		redirection.addFlashAttribute("succes", "Étudiant modifié.");
		return RETOUR_LISTE;
	}

	@PostMapping("/{id}/activation")
	String changerActivation(@PathVariable Long id, @RequestParam boolean actif, RedirectAttributes redirection) {
		Actions.executer(redirection, actif ? "Compte activé." : "Compte désactivé.",
				() -> etudiants.changerActivation(id, actif));
		return RETOUR_LISTE;
	}

	@PostMapping("/{id}/supprimer")
	String supprimer(@PathVariable Long id, RedirectAttributes redirection) {
		Actions.executer(redirection, "Étudiant supprimé.", () -> etudiants.supprimer(id));
		return RETOUR_LISTE;
	}

	@GetMapping("/{id}/encadrant")
	String choisirEncadrant(@PathVariable Long id, Model modele) {
		modele.addAttribute("formulaire", new AffectationFormulaire(etudiants.consulter(id).encadrantId()));
		return afficherAffectation(id, modele);
	}

	@PostMapping("/{id}/encadrant")
	String affecterEncadrant(@PathVariable Long id,
			@Valid @ModelAttribute("formulaire") AffectationFormulaire formulaire, BindingResult erreurs, Model modele,
			RedirectAttributes redirection) {
		if (!Actions.enregistrer(erreurs, () -> etudiants.affecterEncadrant(id, formulaire.enseignantId()))) {
			return afficherAffectation(id, modele);
		}
		redirection.addFlashAttribute("succes", "Encadrant affecté.");
		return RETOUR_LISTE;
	}

	private String afficherAffectation(Long id, Model modele) {
		modele.addAttribute("etudiant", etudiants.consulter(id));
		modele.addAttribute("enseignants", enseignants.listerActifs());
		return "admin/etudiants/encadrant";
	}

}
