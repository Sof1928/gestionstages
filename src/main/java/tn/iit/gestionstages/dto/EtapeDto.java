package tn.iit.gestionstages.dto;

import java.time.LocalDateTime;

import tn.iit.gestionstages.entity.StatutEtape;
import tn.iit.gestionstages.entity.TypeEtape;

/** @param validable vrai si l'encadrant peut valider l'étape maintenant */
public record EtapeDto(Long id, Long stageId, TypeEtape type, String libelle, int ordre, StatutEtape statut,
		String libelleStatut, int avancement, LocalDateTime dateValidation, boolean validable) {
}
