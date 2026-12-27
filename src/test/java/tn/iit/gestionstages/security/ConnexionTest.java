package tn.iit.gestionstages.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.FormLoginRequestBuilder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import tn.iit.gestionstages.dto.EnseignantFormulaire;
import tn.iit.gestionstages.entity.Administrateur;
import tn.iit.gestionstages.entity.Enseignant;
import tn.iit.gestionstages.entity.Etudiant;
import tn.iit.gestionstages.service.EnseignantService;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ConnexionTest {

	@Autowired
	private MockMvc mvc;

	@Autowired
	private EnseignantService enseignants;

	private Long enseignantId;

	@BeforeEach
	void creerUnCompte() {
		enseignantId = enseignants
			.creer(new EnseignantFormulaire("Zayani", "Mohamed", "enseignant@iit.tn", "motdepasse", "Spring"))
			.id();
	}

	private static FormLoginRequestBuilder connexion(String email, String motDePasse) {
		return formLogin("/connexion").user("email", email).password("motDePasse", motDePasse);
	}

	@Test
	void afficheLeFormulaireAvecUnJetonCsrf() throws Exception {
		mvc.perform(get("/connexion"))
			.andExpect(status().isOk())
			.andExpect(content().string(containsString("name=\"_csrf\"")));
	}

	@Test
	void connecteAvecSonRoleSansGarderLeHachageEnSession() throws Exception {
		mvc.perform(connexion("Enseignant@IIT.tn", "motdepasse"))
			.andExpect(redirectedUrl("/"))
			.andExpect(authenticated().withRoles("ENSEIGNANT").withAuthentication(authentification -> {
				UtilisateurConnecte utilisateur = (UtilisateurConnecte) authentification.getPrincipal();
				assertThat(utilisateur.getId()).isEqualTo(enseignantId);
				assertThat(utilisateur.getPassword()).isNull();
			}));
	}

	@Test
	void refuseUnMauvaisMotDePasseEtUnCompteInconnuDeLaMemeFacon() throws Exception {
		mvc.perform(connexion("enseignant@iit.tn", "mauvais"))
			.andExpect(redirectedUrl("/connexion?erreur"))
			.andExpect(unauthenticated());
		mvc.perform(connexion("inconnu@iit.tn", "motdepasse"))
			.andExpect(redirectedUrl("/connexion?erreur"))
			.andExpect(unauthenticated());
	}

	@Test
	void refuseUnCompteDesactive() throws Exception {
		enseignants.changerActivation(enseignantId, false);

		mvc.perform(connexion("enseignant@iit.tn", "motdepasse"))
			.andExpect(redirectedUrl("/connexion?erreur"))
			.andExpect(unauthenticated());
	}

	@Test
	void laDeconnexionFermeLaSession() throws Exception {
		MockHttpSession session = (MockHttpSession) mvc.perform(connexion("enseignant@iit.tn", "motdepasse"))
			.andReturn()
			.getRequest()
			.getSession();
		mvc.perform(get("/").session(session)).andExpect(redirectedUrl("/enseignant/etudiants"));

		mvc.perform(post("/deconnexion").session(session).with(csrf()))
			.andExpect(redirectedUrl("/connexion?deconnexion"));

		assertThat(session.isInvalid()).isTrue();
	}

	@Test
	void lAccueilDependDuRole() throws Exception {
		mvc.perform(get("/")
			.with(user(new UtilisateurConnecte(new Administrateur("Admin", "Prénom", "admin@iit.tn", "x")))))
			.andExpect(redirectedUrl("/admin"));
		mvc.perform(get("/")
			.with(user(new UtilisateurConnecte(new Enseignant("Ens", "Prénom", "ens@iit.tn", "x", "Spring")))))
			.andExpect(redirectedUrl("/enseignant/etudiants"));
		mvc.perform(get("/").with(user(new UtilisateurConnecte(
				new Etudiant("Etu", "Prénom", "etu@iit.tn", "x", "MAT-1", "Informatique", "3e année")))))
			.andExpect(redirectedUrl("/etudiant"));
	}

	@Test
	void unUtilisateurConnecteNeRevoitPasLeFormulaire() throws Exception {
		mvc.perform(get("/connexion")
			.with(user(new UtilisateurConnecte(new Enseignant("Ens", "Prénom", "ens@iit.tn", "x", "Spring")))))
			.andExpect(redirectedUrl("/"));
	}

}
