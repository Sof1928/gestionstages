package tn.iit.gestionstages.mapper;

import tn.iit.gestionstages.dto.EtapeDto;
import tn.iit.gestionstages.dto.StageDto;
import tn.iit.gestionstages.dto.StageFormulaire;
import tn.iit.gestionstages.entity.Etape;
import tn.iit.gestionstages.entity.Stage;
import tn.iit.gestionstages.entity.StatutStage;

public final class StageMapper {

	private StageMapper() {
	}

	public static StageDto versDto(Stage stage) {
		return new StageDto(stage.getId(), stage.getSujet(), stage.getDescription(), stage.getDateDebut(),
				stage.getDateFin(), stage.getStatut(), stage.getStatut().getLibelle(), stage.getNomTuteur(),
				stage.getEmailTuteur(), EtudiantMapper.versDto(stage.getEtudiant()),
				EntrepriseMapper.versDto(stage.getEntreprise()), stage.getProgression(),
				stage.getEtapes().stream().map(StageMapper::versDto).toList());
	}

	public static EtapeDto versDto(Etape etape) {
		Stage stage = etape.getStage();
		boolean validable = stage.getStatut() == StatutStage.EN_COURS && etape.motifRefusValidation().isEmpty();
		return new EtapeDto(etape.getId(), stage.getId(), etape.getType(), etape.getType().getLibelle(),
				etape.getOrdre(), etape.getStatut(), etape.getStatut().getLibelle(), etape.getAvancement(),
				etape.getDateValidation(), validable);
	}

	public static StageFormulaire versFormulaire(StageDto stage) {
		return new StageFormulaire(stage.sujet(), stage.description(), stage.dateDebut(), stage.dateFin(),
				stage.etudiant().id(), stage.entreprise().id(), stage.nomTuteur(), stage.emailTuteur());
	}

}
