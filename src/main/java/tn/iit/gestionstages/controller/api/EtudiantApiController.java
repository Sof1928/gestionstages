package tn.iit.gestionstages.controller.api;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import tn.iit.gestionstages.dto.AvancementRequete;
import tn.iit.gestionstages.dto.DeclarationAvancementDto;
import tn.iit.gestionstages.dto.LivrableDto;
import tn.iit.gestionstages.dto.LivrableRequete;
import tn.iit.gestionstages.dto.ObservationDto;
import tn.iit.gestionstages.dto.ReunionDto;
import tn.iit.gestionstages.dto.StageDto;
import tn.iit.gestionstages.security.UtilisateurConnecte;
import tn.iit.gestionstages.service.EtapeService;
import tn.iit.gestionstages.service.LivrableService;
import tn.iit.gestionstages.service.ObservationService;
import tn.iit.gestionstages.service.ReunionService;
import tn.iit.gestionstages.service.StageService;

/** L'étudiant vient toujours de la session, jamais de l'adresse : il ne peut pas demander le stage d'un autre. */
@RestController
@RequestMapping("/api/etudiant")
public class EtudiantApiController {

	private final StageService stages;

	private final EtapeService etapes;

	private final LivrableService livrables;

	private final ObservationService observations;

	private final ReunionService reunions;

	EtudiantApiController(StageService stages, EtapeService etapes, LivrableService livrables,
			ObservationService observations, ReunionService reunions) {
		this.stages = stages;
		this.etapes = etapes;
		this.livrables = livrables;
		this.observations = observations;
		this.reunions = reunions;
	}

	@GetMapping("/stage")
	StageDto consulterStage(@AuthenticationPrincipal UtilisateurConnecte etudiant) {
		return stages.consulterPourEtudiant(etudiant.getId());
	}

	@GetMapping("/observations")
	List<ObservationDto> listerObservations(@AuthenticationPrincipal UtilisateurConnecte etudiant) {
		return observations.listerPourEtudiant(etudiant.getId());
	}

	@GetMapping("/reunions")
	List<ReunionDto> listerReunions(@AuthenticationPrincipal UtilisateurConnecte etudiant) {
		return reunions.listerPourEtudiant(etudiant.getId());
	}

	@GetMapping("/avancements")
	List<DeclarationAvancementDto> listerAvancements(@AuthenticationPrincipal UtilisateurConnecte etudiant) {
		return etapes.listerDeclarationsPourEtudiant(etudiant.getId());
	}

	@PostMapping("/etapes/{etapeId}/avancements")
	@ResponseStatus(HttpStatus.CREATED)
	DeclarationAvancementDto declarerAvancement(@AuthenticationPrincipal UtilisateurConnecte etudiant,
			@PathVariable Long etapeId, @Valid @RequestBody AvancementRequete requete) {
		return etapes.declarerAvancement(etudiant.getId(), etapeId, requete);
	}

	@GetMapping("/livrables")
	List<LivrableDto> listerLivrables(@AuthenticationPrincipal UtilisateurConnecte etudiant) {
		return livrables.listerPourEtudiant(etudiant.getId());
	}

	@PostMapping("/livrables")
	@ResponseStatus(HttpStatus.CREATED)
	LivrableDto deposerLivrable(@AuthenticationPrincipal UtilisateurConnecte etudiant,
			@Valid @RequestBody LivrableRequete requete) {
		return livrables.deposer(etudiant.getId(), requete);
	}

	@PutMapping("/livrables/{livrableId}")
	LivrableDto modifierLivrable(@AuthenticationPrincipal UtilisateurConnecte etudiant, @PathVariable Long livrableId,
			@Valid @RequestBody LivrableRequete requete) {
		return livrables.modifier(etudiant.getId(), livrableId, requete);
	}

	@DeleteMapping("/livrables/{livrableId}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	void supprimerLivrable(@AuthenticationPrincipal UtilisateurConnecte etudiant, @PathVariable Long livrableId) {
		livrables.supprimer(etudiant.getId(), livrableId);
	}

}
