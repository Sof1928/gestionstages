package tn.iit.gestionstages.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record EntrepriseFormulaire(
		@NotBlank @Size(max = 150) String nom,
		@NotBlank @Size(max = 100) String secteurActivite,
		@Size(max = 200) String adresse,
		@NotBlank @Size(max = 80) String ville,
		@Email @Size(max = 150) String email,
		@Size(max = 20) String telephone) {
}
