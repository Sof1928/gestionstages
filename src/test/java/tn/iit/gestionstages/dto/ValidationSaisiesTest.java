package tn.iit.gestionstages.dto;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.Set;
import java.util.stream.Collectors;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import jakarta.validation.groups.Default;

class ValidationSaisiesTest {

	private static final LocalDate DEBUT = LocalDate.of(2027, 2, 1);

	private static ValidatorFactory fabrique;

	private static Validator validateur;

	@BeforeAll
	static void ouvrir() {
		fabrique = Validation.buildDefaultValidatorFactory();
		validateur = fabrique.getValidator();
	}

	@AfterAll
	static void fermer() {
		fabrique.close();
	}

	private static Set<String> champsInvalides(Object saisie, Class<?>... groupes) {
		return validateur.validate(saisie, groupes)
			.stream()
			.map(violation -> violation.getPropertyPath().toString())
			.collect(Collectors.toSet());
	}

	private static EtudiantFormulaire etudiant(String email, String motDePasse) {
		return new EtudiantFormulaire("Salah", "Ali", email, motDePasse, "MAT-1", "Informatique", "3e année");
	}

	private static StageFormulaire stage(LocalDate fin, Long etudiantId) {
		return new StageFormulaire("Sujet", null, DEBUT, fin, etudiantId, 1L, null, null);
	}

	@Test
	void leMotDePasseNEstObligatoireQuALaCreation() {
		assertThat(champsInvalides(etudiant("ali@iit.tn", ""))).isEmpty();
		assertThat(champsInvalides(etudiant("ali@iit.tn", ""), Default.class, Creation.class))
			.containsExactly("motDePasse");
		assertThat(champsInvalides(etudiant("ali@iit.tn", "court"))).containsExactly("motDePasse");
	}

	@Test
	void signaleLesChampsObligatoiresEtUnEmailInvalide() {
		assertThat(champsInvalides(new EnseignantFormulaire(" ", null, "pas-un-email", null, "")))
			.containsExactlyInAnyOrder("nom", "prenom", "email", "specialite");
	}

	@Test
	void laFinDuStageDoitSuivreSonDebut() {
		assertThat(champsInvalides(stage(DEBUT.plusDays(1), 1L))).isEmpty();
		assertThat(champsInvalides(stage(DEBUT, 1L))).containsExactly("periodeValide");
		assertThat(champsInvalides(stage(null, 1L))).containsExactly("dateFin");
	}

	@Test
	void lEtudiantDuStageNEstObligatoireQuALaCreation() {
		assertThat(champsInvalides(stage(DEBUT.plusDays(1), null))).isEmpty();
		assertThat(champsInvalides(stage(DEBUT.plusDays(1), null), Default.class, Creation.class))
			.containsExactly("etudiantId");
	}

	@ParameterizedTest
	@ValueSource(ints = { -1, 101 })
	void refuseUnPourcentageHorsLimites(int pourcentage) {
		assertThat(champsInvalides(new AvancementRequete(pourcentage, "Texte"))).containsExactly("pourcentage");
	}

	@Test
	void unLivrableContientUneDescriptionOuUnLien() {
		assertThat(champsInvalides(new LivrableRequete("Rapport", "Remis en main propre", ""))).isEmpty();
		assertThat(champsInvalides(new LivrableRequete("Rapport", null, "https://example.org/r"))).isEmpty();
		assertThat(champsInvalides(new LivrableRequete("Rapport", " ", ""))).containsExactly("contenuPresent");
	}

	@ParameterizedTest
	@ValueSource(strings = { "javascript:alert(1)", "data:text/html,x", "ftp://example.org/r", "example.org" })
	void refuseUnLienQuiNEstPasHttp(String url) {
		assertThat(champsInvalides(new LivrableRequete("Rapport", "Texte", url))).containsExactly("url");
	}

}
