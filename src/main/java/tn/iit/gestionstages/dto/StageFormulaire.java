package tn.iit.gestionstages.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** L'étudiant est choisi à la création ; il ne change plus ensuite. */
public record StageFormulaire(
		@NotBlank @Size(max = 200) String sujet,
		@Size(max = 2000) String description,
		@NotNull LocalDate dateDebut,
		@NotNull LocalDate dateFin,
		@NotNull(groups = Creation.class) Long etudiantId,
		@NotNull Long entrepriseId,
		@Size(max = 160) String nomTuteur,
		@Email @Size(max = 150) String emailTuteur) {

	@AssertTrue(message = "La date de fin doit suivre la date de début.")
	public boolean isPeriodeValide() {
		return dateDebut == null || dateFin == null || dateFin.isAfter(dateDebut);
	}

}
