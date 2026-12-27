package tn.iit.gestionstages.dto;

import java.util.List;

public record StatistiquesDto(long nombreEtudiants, long etudiantsSansStage, long etudiantsSansEncadrant,
		long nombreStages, long progressionMoyenne, List<StatistiqueDto> stagesParStatut,
		List<StatistiqueDto> stagesParEntreprise) {
}
