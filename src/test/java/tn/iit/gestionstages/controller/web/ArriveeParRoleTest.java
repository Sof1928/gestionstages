package tn.iit.gestionstages.controller.web;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.http.HttpResponse;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;

/** Vraie connexion sur un vrai serveur, avec les comptes de démonstration : une page par rôle, et aucun lien mort. */
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@ActiveProfiles("dev")
class ArriveeParRoleTest {

	private static final Pattern LIEN = Pattern.compile("(?:href|src)=\"(/[^\"#]*)\"");

	private static final Pattern IDENTIFIANT = Pattern.compile("\\sid=\"([^\"]+)\"");

	@LocalServerPort
	private int port;

	@ParameterizedTest
	@CsvSource({
			"admin@demo.test,          /admin,                Administration des stages, 15",
			"sami.trabelsi@demo.test,  /enseignant/etudiants, Mes étudiants,             5",
			"amine.jaziri@demo.test,   /etudiant,             Mon stage,                 2" })
	void chaqueRoleArriveSurSaPageSansLienMort(String email, String chemin, String titre, int pagesAuMoins)
			throws Exception {
		Navigateur navigateur = new Navigateur(port);

		HttpResponse<String> arrivee = navigateur.connecter(email, "demo1234");

		assertThat(arrivee.statusCode()).isEqualTo(200);
		assertThat(arrivee.uri().getPath()).isEqualTo(chemin);
		assertThat(arrivee.body()).contains("<h1>" + titre + "</h1>");
		assertThat(parcourir(navigateur, chemin)).hasSizeGreaterThanOrEqualTo(pagesAuMoins);
	}

	/** Un identifiant en double coupe le lien entre un champ et son libellé, y compris pour un lecteur d'écran. */
	@ParameterizedTest
	@CsvSource({ "admin@demo.test, /admin", "sami.trabelsi@demo.test, /enseignant/etudiants",
			"amine.jaziri@demo.test, /etudiant" })
	void chaqueIdentifiantEstUniqueDansSaPage(String email, String chemin) throws Exception {
		Navigateur navigateur = new Navigateur(port);
		navigateur.connecter(email, "demo1234");

		assertThat(parcourir(navigateur, chemin)).allSatisfy((adresse, page) -> assertThat(
				IDENTIFIANT.matcher(page).results().map(identifiant -> identifiant.group(1)))
			.as(adresse)
			.doesNotHaveDuplicates());
	}

	/**
	 * Ouvre de proche en proche toutes les adresses internes ; chacune doit répondre 200.
	 * @return le contenu de chaque adresse
	 */
	private static Map<String, String> parcourir(Navigateur navigateur, String depart) throws Exception {
		Map<String, String> pages = new LinkedHashMap<>();
		Set<String> vues = new HashSet<>(Set.of(depart));
		Deque<String> aOuvrir = new ArrayDeque<>(vues);
		while (!aOuvrir.isEmpty()) {
			String adresse = aOuvrir.pop();
			HttpResponse<String> reponse = navigateur.ouvrir(adresse);
			assertThat(reponse.statusCode()).as(adresse).isEqualTo(200);
			pages.put(adresse, reponse.body());
			LIEN.matcher(reponse.body()).results().map(lien -> lien.group(1)).filter(vues::add).forEach(aOuvrir::add);
		}
		return pages;
	}

}
