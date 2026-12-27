package tn.iit.gestionstages.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.iit.gestionstages.dto.ObservationDto;
import tn.iit.gestionstages.dto.ObservationFormulaire;
import tn.iit.gestionstages.entity.Observation;
import tn.iit.gestionstages.entity.Stage;
import tn.iit.gestionstages.mapper.SuiviMapper;
import tn.iit.gestionstages.repository.ObservationRepository;

@Service
@Transactional(readOnly = true)
public class ObservationService {

	private final ObservationRepository observations;

	private final AccesStage acces;

	ObservationService(ObservationRepository observations, AccesStage acces) {
		this.observations = observations;
		this.acces = acces;
	}

	public List<ObservationDto> listerPourEtudiant(Long etudiantId) {
		Long stageId = acces.deLEtudiant(etudiantId).getId();
		return observations.findByStageIdOrderByDateCreationDesc(stageId).stream().map(SuiviMapper::versDto).toList();
	}

	@Transactional
	public ObservationDto ajouter(Long enseignantId, Long stageId, ObservationFormulaire formulaire) {
		Stage stage = acces.encadrePar(enseignantId, stageId);
		acces.verifierEnCours(stage);
		return SuiviMapper.versDto(observations.save(new Observation(stage, stage.getEtudiant().getEncadrant(),
				formulaire.type(), formulaire.contenu(), LocalDateTime.now())));
	}

}
