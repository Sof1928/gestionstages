package tn.iit.gestionstages.dto;

import java.time.LocalDateTime;

import tn.iit.gestionstages.entity.StatutReunion;

public record ReunionDto(Long id, Long stageId, LocalDateTime dateHeure, String lieu, String ordreDuJour,
		String compteRendu, StatutReunion statut, String libelleStatut) {
}
