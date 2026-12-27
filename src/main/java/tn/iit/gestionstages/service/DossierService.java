package tn.iit.gestionstages.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.iit.gestionstages.dto.DossierStageDto;
import tn.iit.gestionstages.entity.Stage;
import tn.iit.gestionstages.mapper.StageMapper;
import tn.iit.gestionstages.mapper.SuiviMapper;
import tn.iit.gestionstages.repository.DeclarationAvancementRepository;
import tn.iit.gestionstages.repository.LivrableRepository;
import tn.iit.gestionstages.repository.ObservationRepository;
import tn.iit.gestionstages.repository.ReunionRepository;

/** Rassemble le stage et tout son suivi pour les pages de l'administrateur et de l'encadrant. */
@Service
@Transactional(readOnly = true)
public class DossierService {

	private final AccesStage acces;

	private final DeclarationAvancementRepository declarations;

	private final ReunionRepository reunions;

	private final ObservationRepository observations;

	private final LivrableRepository livrables;

	DossierService(AccesStage acces, DeclarationAvancementRepository declarations, ReunionRepository reunions,
			ObservationRepository observations, LivrableRepository livrables) {
		this.acces = acces;
		this.declarations = declarations;
		this.reunions = reunions;
		this.observations = observations;
		this.livrables = livrables;
	}

	public DossierStageDto consulter(Long stageId) {
		return assembler(acces.parId(stageId));
	}

	public DossierStageDto consulterPourEncadrant(Long enseignantId, Long stageId) {
		return assembler(acces.encadrePar(enseignantId, stageId));
	}

	private DossierStageDto assembler(Stage stage) {
		Long id = stage.getId();
		return new DossierStageDto(StageMapper.versDto(stage),
				declarations.findByEtapeStageIdOrderByDateDeclarationDesc(id).stream().map(SuiviMapper::versDto).toList(),
				reunions.findByStageIdOrderByDateHeureDesc(id).stream().map(SuiviMapper::versDto).toList(),
				observations.findByStageIdOrderByDateCreationDesc(id).stream().map(SuiviMapper::versDto).toList(),
				livrables.findByStageIdOrderByDateDepotDesc(id).stream().map(SuiviMapper::versDto).toList());
	}

}
