package tn.iit.gestionstages.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;

import tn.iit.gestionstages.entity.Role;
import tn.iit.gestionstages.repository.UtilisateurRepository;
import tn.iit.gestionstages.service.AdministrateurService;

@SpringBootTest(properties = { "app.admin.email=Premier@iit.tn", "app.admin.mot-de-passe=motdepasse" })
class AdministrateurInitialTest {

	@Autowired
	private UtilisateurRepository utilisateurs;

	@Autowired
	private PasswordEncoder encodeur;

	@Autowired
	private AdministrateurInitial initialisation;

	@Test
	void creeUnSeulCompteEtAucuneDonneeDeDemonstration() {
		initialisation.run(null);

		assertThat(utilisateurs.findAll()).singleElement()
			.returns("premier@iit.tn", compte -> compte.getEmail())
			.returns(Role.ADMIN, compte -> compte.getRole())
			.matches(compte -> encodeur.matches("motdepasse", compte.getMotDePasse()));
	}

	@Test
	void neCreeRienSansConfiguration() {
		AdministrateurService service = mock(AdministrateurService.class);

		new AdministrateurInitial(service, "", "").run(null);

		then(service).should(never()).creer(any(), any(), any(), any());
	}

}
