package tn.iit.gestionstages.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record LivrableRequete(
		@NotBlank @Size(max = 150) String titre,
		@Size(max = 2000) String description,
		// Le lien sera cliquable : seul http(s) est accepté, pour exclure « javascript: ».
		@Size(max = 500)
		@Pattern(regexp = "|https?://\\S+", message = "doit commencer par http:// ou https://") String url) {

	@AssertTrue(message = "Indiquez une description ou un lien.")
	public boolean isContenuPresent() {
		return estRempli(description) || estRempli(url);
	}

	private static boolean estRempli(String valeur) {
		return valeur != null && !valeur.isBlank();
	}

}
