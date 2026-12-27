package tn.iit.gestionstages.dto;

import java.util.List;

/** Tout le suivi d'un stage, affiché sur une seule page. */
public record DossierStageDto(StageDto stage, List<DeclarationAvancementDto> declarations, List<ReunionDto> reunions,
		List<ObservationDto> observations, List<LivrableDto> livrables) {
}
