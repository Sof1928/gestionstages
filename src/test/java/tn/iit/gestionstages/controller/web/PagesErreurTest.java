package tn.iit.gestionstages.controller.web;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.http.HttpResponse;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.bind.annotation.GetMapping;

import tn.iit.gestionstages.exception.RegleMetierException;

/** Un vrai serveur est nécessaire : MockMvc ne suit pas la redirection interne vers la page d'erreur. */
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@ActiveProfiles("dev")
@Import(PagesErreurTest.ControleurEnPanne.class)
class PagesErreurTest {

	@Controller
	static class ControleurEnPanne {

		@GetMapping("/admin/essai/panne")
		String panne() {
			throw new IllegalStateException("détail technique secret");
		}

		@GetMapping("/admin/essai/regle")
		String regle() {
			throw new RegleMetierException("Règle non respectée.");
		}

		@GetMapping("/admin/essai/concurrence")
		String concurrence() {
			throw new DataIntegrityViolationException("uk_entreprises_nom");
		}

	}

	@LocalServerPort
	private int port;

	private Navigateur navigateur;

	@BeforeEach
	void ouvrir() {
		navigateur = new Navigateur(port);
	}

	@ParameterizedTest
	@CsvSource({
			"/admin/essai/panne,                 500, Erreur inattendue,  Réessayez dans un instant",
			"/admin/essai/regle,                 409, Action impossible,  Règle non respectée.",
			"/admin/essai/concurrence,           409, Action impossible,  Ces données ont changé entre-temps",
			"/admin/etudiants/999999/modifier,   404, Page introuvable,   Cet étudiant n&#39;existe pas.",
			"/inexistant,                        404, Page introuvable,   existe plus",
			"/admin/etudiants/abc/modifier,      400, Demande invalide,   Erreur <span>400</span>",
			"/etudiant,                          403, Accès refusé,       réservée à un autre utilisateur" })
	void chaqueErreurASaPage(String url, int statut, String titre, String detail) throws Exception {
		navigateur.connecter("admin@demo.test", "demo1234");

		HttpResponse<String> reponse = navigateur.ouvrir(url);

		assertThat(reponse.statusCode()).isEqualTo(statut);
		assertThat(reponse.body()).contains("<h1>" + titre + "</h1>", detail)
			// Le menu reste disponible, et aucun détail technique n'est révélé.
			.contains("href=\"/admin/stages\"")
			.doesNotContain("secret", "uk_entreprises_nom", "Exception");
	}

	@Test
	void lApiGardeLeFormatJsonPourUneAdresseInconnue() throws Exception {
		assertThat(navigateur.ouvrir("/api/admin/inconnu").statusCode()).isEqualTo(401);
		navigateur.connecter("admin@demo.test", "demo1234");

		HttpResponse<String> reponse = navigateur.ouvrir("/api/admin/inconnu");

		assertThat(reponse.statusCode()).isEqualTo(404);
		assertThat(reponse.headers().firstValue("Content-Type")).hasValue("application/problem+json");
		assertThat(reponse.body()).contains("\"detail\":\"Cette adresse n'existe pas.\"");
	}

}
