package tn.iit.gestionstages.dto;

import java.time.LocalDate;
import java.util.List;

import tn.iit.gestionstages.entity.StatutStage;

/** @param progression pourcentage d'étapes validées */
public record StageDto(Long id, String sujet, String description, LocalDate dateDebut, LocalDate dateFin,
		StatutStage statut, String libelleStatut, String nomTuteur, String emailTuteur, EtudiantDto etudiant,
		EntrepriseDto entreprise, int progression, List<EtapeDto> etapes) {
}
