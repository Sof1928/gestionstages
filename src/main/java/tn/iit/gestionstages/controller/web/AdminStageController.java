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
import tn.iit.gestionstages.dto.StageFormulaire;
import tn.iit.gestionstages.entity.StatutStage;
import tn.iit.gestionstages.mapper.StageMapper;
import tn.iit.gestionstages.service.DossierService;
import tn.iit.gestionstages.service.EntrepriseService;
import tn.iit.gestionstages.service.EtudiantService;
import tn.iit.gestionstages.service.StageService;

@Controller
@RequestMapping("/admin/stages")
public class AdminStageController {

	private static final String RETOUR_LISTE = "redirect:/admin/stages";

	private static final String RETOUR_DOSSIER = "redirect:/admin/stages/{id}";

	private final StageService stages;

	private final DossierService dossiers;

	private final EtudiantService etudiants;

	private final EntrepriseService entreprises;

	AdminStageController(StageService stages, DossierService dossiers, EtudiantService etudiants,
			EntrepriseService entreprises) {
		this.stages = stages;
		this.dossiers = dossiers;
		this.etudiants = etudiants;
		this.entreprises = entreprises;
	}

	@GetMapping
	String lister(Model modele) {
		modele.addAttribute("stages", stages.lister());
		return "admin/stages/liste";
	}

	@GetMapping("/{id}")
	String consulter(@PathVariable Long id, Model modele) {
		modele.addAttribute("dossier", dossiers.consulter(id));
		return "admin/stages/dossier";
	}

	@GetMapping("/nouveau")
	String nouveau(@ModelAttribute("formulaire") StageFormulaire formulaire, Model modele) {
		return afficherCreation(modele);
	}

	@PostMapping
	String creer(@Validated({ Default.class, Creation.class }) @ModelAttribute("formulaire") StageFormulaire formulaire,
			BindingResult erreurs, Model modele, RedirectAttributes redirection) {
		if (!Actions.enregistrer(erreurs, () -> stages.creer(formulaire))) {
			return afficherCreation(modele);
		}
		redirection.addFlashAttribute("succes", "Stage créé.");
		return RETOUR_LISTE;
	}

	@GetMapping("/{id}/modifier")
	String modifier(@PathVariable Long id, Model modele) {
		modele.addAttribute("formulaire", StageMapper.versFormulaire(stages.consulter(id)));
		return afficherModification(id, modele);
	}

	@PostMapping("/{id}")
	String enregistrer(@PathVariable Long id, @Valid @ModelAttribute("formulaire") StageFormulaire formulaire,
			BindingResult erreurs, Model modele, RedirectAttributes redirection) {
		if (!Actions.enregistrer(erreurs, () -> stages.modifier(id, formulaire))) {
			return afficherModification(id, modele);
		}
		redirection.addFlashAttribute("succes", "Stage modifié.");
		return RETOUR_DOSSIER;
	}

	@PostMapping("/{id}/statut")
	String changerStatut(@PathVariable Long id, @RequestParam StatutStage statut, RedirectAttributes redirection) {
		Actions.executer(redirection, "Le stage est maintenant à l'état « " + statut.getLibelle() + " ».",
				() -> stages.changerStatut(id, statut));
		return RETOUR_DOSSIER;
	}

	@PostMapping("/{id}/supprimer")
	String supprimer(@PathVariable Long id, RedirectAttributes redirection) {
		Actions.executer(redirection, "Stage supprimé.", () -> stages.supprimer(id));
		return RETOUR_LISTE;
	}

	private String afficherCreation(Model modele) {
		modele.addAttribute("etudiants", etudiants.listerSansStage());
		modele.addAttribute("entreprises", entreprises.lister());
		return "admin/stages/formulaire";
	}

	private String afficherModification(Long id, Model modele) {
		modele.addAttribute("stage", stages.consulter(id));
		modele.addAttribute("entreprises", entreprises.lister());
		return "admin/stages/formulaire";
	}

}
