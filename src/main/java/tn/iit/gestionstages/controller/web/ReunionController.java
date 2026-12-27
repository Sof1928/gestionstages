package tn.iit.gestionstages.controller.web;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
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
import tn.iit.gestionstages.dto.ReunionDto;
import tn.iit.gestionstages.dto.ReunionFormulaire;
import tn.iit.gestionstages.entity.StatutReunion;
import tn.iit.gestionstages.mapper.SuiviMapper;
import tn.iit.gestionstages.security.UtilisateurConnecte;
import tn.iit.gestionstages.service.DossierService;
import tn.iit.gestionstages.service.ReunionService;

/** Réunions de suivi, planifiées et tenues par l'encadrant du stage. */
@Controller
@RequestMapping("/enseignant")
public class ReunionController {

	private static final String RETOUR_DOSSIER = "redirect:/enseignant/stages/";

	private final ReunionService reunions;

	private final DossierService dossiers;

	ReunionController(ReunionService reunions, DossierService dossiers) {
		this.reunions = reunions;
		this.dossiers = dossiers;
	}

	@GetMapping("/stages/{stageId}/reunions/nouvelle")
	String nouvelle(@AuthenticationPrincipal UtilisateurConnecte enseignant, @PathVariable Long stageId,
			@ModelAttribute("formulaire") ReunionFormulaire formulaire, Model modele) {
		return afficherFormulaire(enseignant, stageId, modele);
	}

	@PostMapping("/stages/{stageId}/reunions")
	String creer(@AuthenticationPrincipal UtilisateurConnecte enseignant, @PathVariable Long stageId,
			@Valid @ModelAttribute("formulaire") ReunionFormulaire formulaire, BindingResult erreurs, Model modele,
			RedirectAttributes redirection) {
		if (!Actions.enregistrer(erreurs, () -> reunions.creer(enseignant.getId(), stageId, formulaire))) {
			return afficherFormulaire(enseignant, stageId, modele);
		}
		redirection.addFlashAttribute("succes", "Réunion ajoutée.");
		return RETOUR_DOSSIER + stageId;
	}

	@GetMapping("/reunions/{reunionId}/modifier")
	String modifier(@AuthenticationPrincipal UtilisateurConnecte enseignant, @PathVariable Long reunionId,
			Model modele) {
		ReunionDto reunion = reunions.consulterPourEncadrant(enseignant.getId(), reunionId);
		modele.addAttribute("formulaire", SuiviMapper.versFormulaire(reunion));
		return afficherFormulaire(enseignant, reunion.stageId(), modele);
	}

	@PostMapping("/reunions/{reunionId}")
	String enregistrer(@AuthenticationPrincipal UtilisateurConnecte enseignant, @PathVariable Long reunionId,
			@Valid @ModelAttribute("formulaire") ReunionFormulaire formulaire, BindingResult erreurs, Model modele,
			RedirectAttributes redirection) {
		Long stageId = reunions.consulterPourEncadrant(enseignant.getId(), reunionId).stageId();
		if (!Actions.enregistrer(erreurs, () -> reunions.modifier(enseignant.getId(), reunionId, formulaire))) {
			return afficherFormulaire(enseignant, stageId, modele);
		}
		redirection.addFlashAttribute("succes", "Réunion modifiée.");
		return RETOUR_DOSSIER + stageId;
	}

	@PostMapping("/reunions/{reunionId}/supprimer")
	String supprimer(@AuthenticationPrincipal UtilisateurConnecte enseignant, @PathVariable Long reunionId,
			RedirectAttributes redirection) {
		Long stageId = reunions.consulterPourEncadrant(enseignant.getId(), reunionId).stageId();
		Actions.executer(redirection, "Réunion supprimée.", () -> reunions.supprimer(enseignant.getId(), reunionId));
		return RETOUR_DOSSIER + stageId;
	}

	private String afficherFormulaire(UtilisateurConnecte enseignant, Long stageId, Model modele) {
		modele.addAttribute("stage", dossiers.consulterPourEncadrant(enseignant.getId(), stageId).stage());
		modele.addAttribute("statuts", StatutReunion.values());
		return "enseignant/reunion";
	}

}
