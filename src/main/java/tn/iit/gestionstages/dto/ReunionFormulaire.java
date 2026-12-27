package tn.iit.gestionstages.dto;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import tn.iit.gestionstages.entity.StatutReunion;

public record ReunionFormulaire(
		@NotNull LocalDateTime dateHeure,
		@NotBlank @Size(max = 300) String lieu,
		@NotBlank @Size(max = 500) String ordreDuJour,
		@Size(max = 2000) String compteRendu,
		@NotNull StatutReunion statut) {
}
