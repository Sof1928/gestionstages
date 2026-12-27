package tn.iit.gestionstages.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.assertThatNoException;
import static org.mockito.BDDMockito.given;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import tn.iit.gestionstages.entity.Enseignant;
import tn.iit.gestionstages.exception.ChampInvalideException;
import tn.iit.gestionstages.repository.UtilisateurRepository;

@ExtendWith(MockitoExtension.class)
class GestionComptesTest {

	private final BCryptPasswordEncoder encodeur = new BCryptPasswordEncoder(4);

	@Mock
	private UtilisateurRepository utilisateurs;

	private GestionComptes comptes;

	@BeforeEach
	void preparer() {
		comptes = new GestionComptes(utilisateurs, encodeur);
	}

	@Test
	void hacheLeMotDePasseAvecBCrypt() {
		String hachage = comptes.hacher("motdepasse");

		assertThat(hachage).startsWith("$2").doesNotContain("motdepasse");
		assertThat(encodeur.matches("motdepasse", hachage)).isTrue();
	}

	@Test
	void refuseUnMotDePasseAbsentOuTropLongPourBCrypt() {
		assertThatExceptionOfType(ChampInvalideException.class).isThrownBy(() -> comptes.hacher(" "))
			.returns("motDePasse", ChampInvalideException::getChamp);
		// 40 caractères accentués occupent 80 octets.
		assertThatExceptionOfType(ChampInvalideException.class).isThrownBy(() -> comptes.hacher("é".repeat(40)));
		assertThatNoException().isThrownBy(() -> comptes.hacher("a".repeat(72)));
	}

	@Test
	void refuseUnEmailDejaUtiliseQuelleQueSoitSaCasse() {
		given(utilisateurs.existsByEmail("pris@iit.tn")).willReturn(true);

		assertThatExceptionOfType(ChampInvalideException.class)
			.isThrownBy(() -> comptes.verifierEmailDisponible(" Pris@IIT.tn "))
			.returns("email", ChampInvalideException::getChamp);
	}

	@Test
	void modifierSansMotDePasseConserveLActuelEtAccepteSonPropreEmail() {
		Enseignant compte = Exemples.enseignant(Exemples.ENCADRANT);

		comptes.modifier(compte, "Nouveau", "Prénom", compte.getEmail().toUpperCase(), "");

		assertThat(compte.getNom()).isEqualTo("Nouveau");
		assertThat(compte.getMotDePasse()).isEqualTo("ancien-hachage");
	}

	@Test
	void modifierAvecUnEmailPrisNeChangeRien() {
		Enseignant compte = Exemples.enseignant(Exemples.ENCADRANT);
		given(utilisateurs.existsByEmail("pris@iit.tn")).willReturn(true);

		assertThatExceptionOfType(ChampInvalideException.class)
			.isThrownBy(() -> comptes.modifier(compte, "Nouveau", "Prénom", "pris@iit.tn", "nouveau-mdp"));
		assertThat(compte.getNom()).isEqualTo("Zayani");
		assertThat(compte.getMotDePasse()).isEqualTo("ancien-hachage");
	}

}
