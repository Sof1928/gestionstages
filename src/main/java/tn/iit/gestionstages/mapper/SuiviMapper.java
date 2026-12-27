package tn.iit.gestionstages.mapper;

import tn.iit.gestionstages.dto.DeclarationAvancementDto;
import tn.iit.gestionstages.dto.LivrableDto;
import tn.iit.gestionstages.dto.ObservationDto;
import tn.iit.gestionstages.dto.ReunionDto;
import tn.iit.gestionstages.dto.ReunionFormulaire;
import tn.iit.gestionstages.entity.DeclarationAvancement;
import tn.iit.gestionstages.entity.Livrable;
import tn.iit.gestionstages.entity.Observation;
import tn.iit.gestionstages.entity.Reunion;

public final class SuiviMapper {

	private SuiviMapper() {
	}

	public static DeclarationAvancementDto versDto(DeclarationAvancement declaration) {
		return new DeclarationAvancementDto(declaration.getId(), declaration.getEtape().getId(),
				declaration.getEtape().getType().getLibelle(), declaration.getPourcentage(),
				declaration.getDescription(), declaration.getDateDeclaration());
	}

	public static ReunionDto versDto(Reunion reunion) {
		return new ReunionDto(reunion.getId(), reunion.getStage().getId(), reunion.getDateHeure(), reunion.getLieu(),
				reunion.getOrdreDuJour(), reunion.getCompteRendu(), reunion.getStatut(),
				reunion.getStatut().getLibelle());
	}

	public static ObservationDto versDto(Observation observation) {
		return new ObservationDto(observation.getId(), observation.getType(), observation.getType().getLibelle(),
				observation.getContenu(), observation.getDateCreation(), observation.getAuteur().getNomComplet());
	}

	public static LivrableDto versDto(Livrable livrable) {
		return new LivrableDto(livrable.getId(), livrable.getTitre(), livrable.getDescription(), livrable.getUrl(),
				livrable.getDateDepot());
	}

	public static ReunionFormulaire versFormulaire(ReunionDto reunion) {
		return new ReunionFormulaire(reunion.dateHeure(), reunion.lieu(), reunion.ordreDuJour(), reunion.compteRendu(),
				reunion.statut());
	}

}
