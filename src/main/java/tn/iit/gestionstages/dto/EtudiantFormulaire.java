package tn.iit.gestionstages.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** En modification, un mot de passe vide conserve le mot de passe actuel. */
public record EtudiantFormulaire(
		@NotBlank @Size(max = 80) String nom,
		@NotBlank @Size(max = 80) String prenom,
		@NotBlank @Email @Size(max = 150) String email,
		@NotBlank(groups = Creation.class)
		@Pattern(regexp = "|.{8,}", message = "doit contenir au moins 8 caractères") String motDePasse,
		@NotBlank @Size(max = 20) String matricule,
		@NotBlank @Size(max = 100) String filiere,
		@NotBlank @Size(max = 50) String niveau) {
}
