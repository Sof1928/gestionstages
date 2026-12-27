package tn.iit.gestionstages.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.iit.gestionstages.dto.ReunionDto;
import tn.iit.gestionstages.dto.ReunionFormulaire;
import tn.iit.gestionstages.entity.Reunion;
import tn.iit.gestionstages.entity.Stage;
import tn.iit.gestionstages.exception.RessourceIntrouvableException;
import tn.iit.gestionstages.mapper.SuiviMapper;
import tn.iit.gestionstages.repository.ReunionRepository;

@Service
@Transactional(readOnly = true)
public class ReunionService {

	private final ReunionRepository reunions;

	private final AccesStage acces;

	ReunionService(ReunionRepository reunions, AccesStage acces) {
		this.reunions = reunions;
		this.acces = acces;
	}

	public List<ReunionDto> listerPourEtudiant(Long etudiantId) {
		Long stageId = acces.deLEtudiant(etudiantId).getId();
		return reunions.findByStageIdOrderByDateHeureDesc(stageId).stream().map(SuiviMapper::versDto).toList();
	}

	public ReunionDto consulterPourEncadrant(Long enseignantId, Long reunionId) {
		return SuiviMapper.versDto(charger(enseignantId, reunionId));
	}

	@Transactional
	public ReunionDto creer(Long enseignantId, Long stageId, ReunionFormulaire formulaire) {
		Stage stage = acces.encadrePar(enseignantId, stageId);
		acces.verifierEnCours(stage);
		Reunion reunion = new Reunion(stage, formulaire.dateHeure(), formulaire.lieu(), formulaire.ordreDuJour());
		reunion.setCompteRendu(formulaire.compteRendu());
		reunion.setStatut(formulaire.statut());
		return SuiviMapper.versDto(reunions.save(reunion));
	}

	@Transactional
	public ReunionDto modifier(Long enseignantId, Long reunionId, ReunionFormulaire formulaire) {
		Reunion reunion = charger(enseignantId, reunionId);
		acces.verifierEnCours(reunion.getStage());
		reunion.setDateHeure(formulaire.dateHeure());
		reunion.setLieu(formulaire.lieu());
		reunion.setOrdreDuJour(formulaire.ordreDuJour());
		reunion.setCompteRendu(formulaire.compteRendu());
		reunion.setStatut(formulaire.statut());
		return SuiviMapper.versDto(reunion);
	}

	@Transactional
	public void supprimer(Long enseignantId, Long reunionId) {
		Reunion reunion = charger(enseignantId, reunionId);
		acces.verifierEnCours(reunion.getStage());
		reunions.delete(reunion);
	}

	private Reunion charger(Long enseignantId, Long reunionId) {
		Reunion reunion = reunions.findAvecStageById(reunionId)
			.orElseThrow(() -> new RessourceIntrouvableException("Cette réunion n'existe pas."));
		acces.verifierEncadrant(reunion.getStage(), enseignantId);
		return reunion;
	}

}
