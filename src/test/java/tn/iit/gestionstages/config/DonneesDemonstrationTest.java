package tn.iit.gestionstages.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import tn.iit.gestionstages.dto.StatistiqueDto;
import tn.iit.gestionstages.dto.StatistiquesDto;
import tn.iit.gestionstages.service.StatistiquesService;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
class DonneesDemonstrationTest {

	@Autowired
	private MockMvc mvc;

	@Autowired
	private DonneesDemonstration donnees;

	@Autowired
	private StatistiquesService statistiques;

	@ParameterizedTest
	@CsvSource({ "admin@demo.test, ADMIN", "sami.trabelsi@demo.test, ENSEIGNANT", "amine.jaziri@demo.test, ETUDIANT" })
	void chaqueRoleDisposeDUnCompte(String email, String role) throws Exception {
		mvc.perform(formLogin("/connexion").user("email", email).password("motDePasse", DonneesDemonstration.MOT_DE_PASSE))
			.andExpect(authenticated().withRoles(role));
	}

	@Test
	void illustreChaqueStatutSansDoublonAuRedemarrage() {
		donnees.run(null);

		StatistiquesDto resultat = statistiques.calculer();
		assertThat(resultat.nombreEtudiants()).isEqualTo(5);
		assertThat(resultat.etudiantsSansStage()).isEqualTo(1);
		assertThat(resultat.stagesParStatut()).extracting(StatistiqueDto::nombre).containsExactly(1L, 2L, 1L);
	}

}
