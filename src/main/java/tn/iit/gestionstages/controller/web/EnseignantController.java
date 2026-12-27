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
import tn.iit.gestionstages.dto.ObservationFormulaire;
import tn.iit.gestionstages.entity.TypeObservation;
import tn.iit.gestionstages.security.UtilisateurConnecte;
import tn.iit.gestionstages.service.DossierService;
import tn.iit.gestionstages.service.EtapeService;
import tn.iit.gestionstages.service.ObservationService;
import tn.iit.gestionstages.service.StageService;

/** Chaque appel transmet l'identifiant de l'enseignant connecté : les services refusent les étudiants des autres. */
@Controller
@RequestMapping("/enseignant")
public class EnseignantController {

	private static final String RETOUR_DOSSIER = "redirect:/enseignant/stages/{stageId}";

	private final StageService stages;

	private final DossierService dossiers;

	private final ObservationService observations;

	private final EtapeService etapes;

	EnseignantController(StageService stages, DossierService dossiers, ObservationService observations,
			EtapeService etapes) {
		this.stages = stages;
		this.dossiers = dossiers;
		this.observations = observations;
		this.etapes = etapes;
	}

	@GetMapping("/etudiants")
	String listerEtudiants(@AuthenticationPrincipal UtilisateurConnecte enseignant, Model modele) {
		modele.addAttribute("encadrements", stages.listerEtudiantsEncadres(enseignant.getId()));
		return "enseignant/etudiants";
	}

	@GetMapping("/stages/{stageId}")
	String consulter(@AuthenticationPrincipal UtilisateurConnecte enseignant, @PathVariable Long stageId,
			@ModelAttribute("formulaire") ObservationFormulaire formulaire, Model modele) {
		return afficherDossier(enseignant, stageId, modele);
	}

	@PostMapping("/stages/{stageId}/observations")
	String ajouterObservation(@AuthenticationPrincipal UtilisateurConnecte enseignant, @PathVariable Long stageId,
			@Valid @ModelAttribute("formulaire") ObservationFormulaire formulaire, BindingResult erreurs, Model modele,
			RedirectAttributes redirection) {
		if (!Actions.enregistrer(erreurs, () -> observations.ajouter(enseignant.getId(), stageId, formulaire))) {
			return afficherDossier(enseignant, stageId, modele);
		}
		redirection.addFlashAttribute("succes", formulaire.type().getLibelle() + " ajoutée.");
		return RETOUR_DOSSIER;
	}

	@PostMapping("/stages/{stageId}/etapes/{etapeId}/valider")
	String validerEtape(@AuthenticationPrincipal UtilisateurConnecte enseignant, @PathVariable Long stageId,
			@PathVariable Long etapeId, RedirectAttributes redirection) {
		Actions.executer(redirection, "Étape validée.", () -> etapes.valider(enseignant.getId(), etapeId));
		return RETOUR_DOSSIER;
	}

	private String afficherDossier(UtilisateurConnecte enseignant, Long stageId, Model modele) {
		modele.addAttribute("dossier", dossiers.consulterPourEncadrant(enseignant.getId(), stageId));
		modele.addAttribute("types", TypeObservation.values());
		return "enseignant/dossier";
	}

}
