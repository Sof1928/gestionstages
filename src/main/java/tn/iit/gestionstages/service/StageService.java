package tn.iit.gestionstages.service;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.iit.gestionstages.dto.EtudiantEncadreDto;
import tn.iit.gestionstages.dto.StageDto;
import tn.iit.gestionstages.dto.StageFormulaire;
import tn.iit.gestionstages.entity.Enseignant;
import tn.iit.gestionstages.entity.Entreprise;
import tn.iit.gestionstages.entity.Etudiant;
import tn.iit.gestionstages.entity.Stage;
import tn.iit.gestionstages.entity.StatutStage;
import tn.iit.gestionstages.exception.ChampInvalideException;
import tn.iit.gestionstages.exception.RegleMetierException;
import tn.iit.gestionstages.exception.RessourceIntrouvableException;
import tn.iit.gestionstages.mapper.EtudiantMapper;
import tn.iit.gestionstages.mapper.StageMapper;
import tn.iit.gestionstages.repository.EntrepriseRepository;
import tn.iit.gestionstages.repository.EtudiantRepository;
import tn.iit.gestionstages.repository.StageRepository;

@Service
@Transactional(readOnly = true)
public class StageService {

	private final StageRepository stages;

	private final EtudiantRepository etudiants;

	private final EntrepriseRepository entreprises;

	private final AccesStage acces;

	StageService(StageRepository stages, EtudiantRepository etudiants, EntrepriseRepository entreprises,
			AccesStage acces) {
		this.stages = stages;
		this.etudiants = etudiants;
		this.entreprises = entreprises;
		this.acces = acces;
	}

	public List<StageDto> lister() {
		return stages.findAvecDetailsByOrderByDateDebutDesc().stream().map(StageMapper::versDto).toList();
	}

	public StageDto consulter(Long id) {
		return StageMapper.versDto(acces.parId(id));
	}

	public StageDto consulterPourEtudiant(Long etudiantId) {
		return StageMapper.versDto(acces.deLEtudiant(etudiantId));
	}

	/** Tous les étudiants affectés à l'enseignant, y compris ceux qui n'ont pas encore de stage. */
	public List<EtudiantEncadreDto> listerEtudiantsEncadres(Long enseignantId) {
		Map<Long, StageDto> stageParEtudiant = stages
			.findAvecDetailsByEtudiantEncadrantIdOrderByDateDebutDesc(enseignantId)
			.stream()
			.map(StageMapper::versDto)
			.collect(Collectors.toMap(stage -> stage.etudiant().id(), Function.identity()));
		return etudiants.findByEncadrantIdOrderByNomAscPrenomAsc(enseignantId)
			.stream()
			.map(etudiant -> new EtudiantEncadreDto(EtudiantMapper.versDto(etudiant),
					stageParEtudiant.get(etudiant.getId())))
			.toList();
	}

	@Transactional
	public StageDto creer(StageFormulaire formulaire) {
		Etudiant etudiant = etudiants.findById(formulaire.etudiantId())
			.orElseThrow(() -> new RessourceIntrouvableException("Cet étudiant n'existe pas."));
		if (stages.existsByEtudiantId(etudiant.getId())) {
			throw new ChampInvalideException("etudiantId", "Cet étudiant a déjà un stage.");
		}
		Stage stage = new Stage(formulaire.sujet(), formulaire.dateDebut(), formulaire.dateFin(), etudiant,
				chargerEntreprise(formulaire.entrepriseId()));
		copierDetails(formulaire, stage);
		return StageMapper.versDto(stages.save(stage));
	}

	@Transactional
	public StageDto modifier(Long id, StageFormulaire formulaire) {
		Stage stage = acces.parId(id);
		stage.setSujet(formulaire.sujet());
		stage.setDateDebut(formulaire.dateDebut());
		stage.setDateFin(formulaire.dateFin());
		stage.setEntreprise(chargerEntreprise(formulaire.entrepriseId()));
		copierDetails(formulaire, stage);
		return StageMapper.versDto(stage);
	}

	@Transactional
	public StageDto changerStatut(Long id, StatutStage nouveauStatut) {
		Stage stage = acces.parId(id);
		switch (nouveauStatut) {
			case PLANIFIE -> throw new RegleMetierException("Un stage ne peut pas revenir à l'état planifié.");
			case EN_COURS -> verifierDemarrage(stage);
			case TERMINE -> verifierFin(stage);
		}
		stage.setStatut(nouveauStatut);
		return StageMapper.versDto(stage);
	}

	@Transactional
	public void supprimer(Long id) {
		Stage stage = acces.parId(id);
		if (stage.getStatut() != StatutStage.PLANIFIE) {
			throw new RegleMetierException("Seul un stage planifié peut être supprimé : le suivi serait perdu.");
		}
		stages.delete(stage);
	}

	private static void verifierDemarrage(Stage stage) {
		if (stage.getStatut() != StatutStage.PLANIFIE) {
			throw new RegleMetierException("Seul un stage planifié peut démarrer.");
		}
		Enseignant encadrant = stage.getEtudiant().getEncadrant();
		if (encadrant == null || !encadrant.isActif()) {
			throw new RegleMetierException("Affectez d'abord un encadrant actif à l'étudiant.");
		}
	}

	private static void verifierFin(Stage stage) {
		if (stage.getStatut() != StatutStage.EN_COURS) {
			throw new RegleMetierException("Seul un stage en cours peut être terminé.");
		}
		if (stage.getProgression() < 100) {
			throw new RegleMetierException("Toutes les étapes doivent être validées avant de terminer le stage.");
		}
	}

	private Entreprise chargerEntreprise(Long id) {
		return entreprises.findById(id)
			.orElseThrow(() -> new RessourceIntrouvableException("Cette entreprise n'existe pas."));
	}

	private static void copierDetails(StageFormulaire formulaire, Stage stage) {
		stage.setDescription(formulaire.description());
		stage.setNomTuteur(formulaire.nomTuteur());
		stage.setEmailTuteur(formulaire.emailTuteur());
	}

}
