package tn.iit.gestionstages.service;

import org.springframework.stereotype.Component;

import tn.iit.gestionstages.entity.Enseignant;
import tn.iit.gestionstages.entity.Stage;
import tn.iit.gestionstages.entity.StatutStage;
import tn.iit.gestionstages.exception.AccesRefuseException;
import tn.iit.gestionstages.exception.RegleMetierException;
import tn.iit.gestionstages.exception.RessourceIntrouvableException;
import tn.iit.gestionstages.repository.StageRepository;

/** Point unique du contrôle par propriétaire : tous les services de suivi passent par ici. */
@Component
class AccesStage {

	private final StageRepository stages;

	AccesStage(StageRepository stages) {
		this.stages = stages;
	}

	Stage parId(Long stageId) {
		return stages.findAvecDetailsById(stageId)
			.orElseThrow(() -> new RessourceIntrouvableException("Ce stage n'existe pas."));
	}

	Stage deLEtudiant(Long etudiantId) {
		return stages.findAvecDetailsByEtudiantId(etudiantId)
			.orElseThrow(() -> new RessourceIntrouvableException("Aucun stage ne vous est attribué."));
	}

	Stage encadrePar(Long enseignantId, Long stageId) {
		Stage stage = parId(stageId);
		verifierEncadrant(stage, enseignantId);
		return stage;
	}

	void verifierEncadrant(Stage stage, Long enseignantId) {
		Enseignant encadrant = stage.getEtudiant().getEncadrant();
		if (encadrant == null || !encadrant.getId().equals(enseignantId)) {
			throw new AccesRefuseException("Cet étudiant ne vous est pas affecté.");
		}
	}

	void verifierEtudiant(Stage stage, Long etudiantId) {
		if (!stage.getEtudiant().getId().equals(etudiantId)) {
			throw new AccesRefuseException("Ce stage n'est pas le vôtre.");
		}
	}

	void verifierEnCours(Stage stage) {
		if (stage.getStatut() != StatutStage.EN_COURS) {
			throw new RegleMetierException("Le suivi n'est modifiable que pendant un stage en cours.");
		}
	}

}
