package tn.iit.gestionstages.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import tn.iit.gestionstages.dto.LivrableRequete;
import tn.iit.gestionstages.entity.Administrateur;
import tn.iit.gestionstages.entity.Enseignant;
import tn.iit.gestionstages.entity.Entreprise;
import tn.iit.gestionstages.entity.Etudiant;
import tn.iit.gestionstages.entity.Role;
import tn.iit.gestionstages.entity.Stage;
import tn.iit.gestionstages.entity.StatutStage;
import tn.iit.gestionstages.repository.EntrepriseRepository;
import tn.iit.gestionstages.repository.LivrableRepository;
import tn.iit.gestionstages.repository.StageRepository;
import tn.iit.gestionstages.repository.UtilisateurRepository;
import tn.iit.gestionstages.service.DossierService;
import tn.iit.gestionstages.service.LivrableService;

/** Contrôle d'accès par rôle, puis par propriétaire, à travers de vraies requêtes HTTP. */
@SpringBootTest
@AutoConfigureMockMvc
@Import(ControleAccesTest.ControleurEssai.class)
@Transactional
class ControleAccesTest {

	/** Remplace les vrais écrans, qui n'arrivent qu'aux phases 4 et 5, mais appelle les vrais services. */
	@RestController
	static class ControleurEssai {

		private final DossierService dossiers;

		private final LivrableService livrables;

		ControleurEssai(DossierService dossiers, LivrableService livrables) {
			this.dossiers = dossiers;
			this.livrables = livrables;
		}

		@GetMapping({ "/admin/essai", "/enseignant/essai", "/etudiant/essai", "/api/admin/essai",
				"/api/etudiant/essai", "/api/autre/essai" })
		String lire() {
			return "ok";
		}

		@PostMapping({ "/enseignant/essai", "/api/etudiant/essai" })
		String ecrire() {
			return "ok";
		}

		@GetMapping("/enseignant/essai/stages/{id}")
		String stage(@AuthenticationPrincipal UtilisateurConnecte utilisateur, @PathVariable Long id) {
			return dossiers.consulterPourEncadrant(utilisateur.getId(), id).stage().sujet();
		}

		@DeleteMapping("/api/etudiant/essai/livrables/{id}")
		void supprimer(@AuthenticationPrincipal UtilisateurConnecte utilisateur, @PathVariable Long id) {
			livrables.supprimer(utilisateur.getId(), id);
		}

	}

	@Autowired
	private MockMvc mvc;

	@Autowired
	private UtilisateurRepository utilisateurs;

	@Autowired
	private EntrepriseRepository entreprises;

	@Autowired
	private StageRepository stages;

	@Autowired
	private LivrableRepository livrables;

	@Autowired
	private LivrableService livrableService;

	private Administrateur admin;

	private Enseignant encadrant;

	private Enseignant autreEnseignant;

	private Etudiant etudiant;

	private Etudiant autreEtudiant;

	private Stage stage;

	@BeforeEach
	void creerLesComptes() {
		admin = utilisateurs.save(new Administrateur("Admin", "Prénom", "admin@iit.tn", "x"));
		encadrant = utilisateurs.save(new Enseignant("Encadrant", "Prénom", "encadrant@iit.tn", "x", "Spring"));
		autreEnseignant = utilisateurs.save(new Enseignant("Autre", "Prénom", "autre@iit.tn", "x", "Spring"));
		etudiant = utilisateurs.save(new Etudiant("Salah", "Ali", "ali@iit.tn", "x", "MAT-1", "Info", "3e année"));
		autreEtudiant = utilisateurs.save(new Etudiant("Ben", "Mia", "mia@iit.tn", "x", "MAT-2", "Info", "3e année"));
		etudiant.setEncadrant(encadrant);
		autreEtudiant.setEncadrant(autreEnseignant);
		stage = stages.save(new Stage("Sujet d'Ali", LocalDate.of(2027, 2, 1), LocalDate.of(2027, 5, 31), etudiant,
				entreprises.save(new Entreprise("Telnet", "Informatique", "Sfax"))));
		stage.setStatut(StatutStage.EN_COURS);
	}

	private RequestPostProcessor en(Role role) {
		return switch (role) {
			case ADMIN -> user(new UtilisateurConnecte(admin));
			case ENSEIGNANT -> user(new UtilisateurConnecte(encadrant));
			case ETUDIANT -> user(new UtilisateurConnecte(etudiant));
		};
	}

	@ParameterizedTest
	@CsvSource({
			"/admin/essai,          200, 403, 403",
			"/enseignant/essai,     403, 200, 403",
			"/etudiant/essai,       403, 403, 200",
			"/api/admin/essai,      200, 403, 403",
			"/api/etudiant/essai,   403, 403, 200",
			"/api/autre/essai,      403, 403, 403" })
	void chaqueRoleNAccedeQuASonEspace(String url, int admin, int enseignant, int etudiant) throws Exception {
		mvc.perform(get(url).with(en(Role.ADMIN))).andExpect(status().is(admin));
		mvc.perform(get(url).with(en(Role.ENSEIGNANT))).andExpect(status().is(enseignant));
		mvc.perform(get(url).with(en(Role.ETUDIANT))).andExpect(status().is(etudiant));
	}

	@ParameterizedTest
	@ValueSource(strings = { "/", "/admin/essai", "/enseignant/essai", "/etudiant/essai", "/inexistant" })
	void unePageRedirigeUnVisiteurVersLaConnexion(String url) throws Exception {
		mvc.perform(get(url)).andExpect(status().isFound()).andExpect(redirectedUrl("/connexion"));
	}

	@ParameterizedTest
	@ValueSource(strings = { "/api/admin/essai", "/api/etudiant/essai", "/api/autre/essai" })
	void lApiRepond401EnJsonAUnVisiteur(String url) throws Exception {
		mvc.perform(get(url))
			.andExpect(status().isUnauthorized())
			.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
			.andExpect(jsonPath("$.status").value(401))
			.andExpect(jsonPath("$.detail").value("Connectez-vous pour continuer."));
	}

	@Test
	void uneEcritureSansJetonCsrfEstRefusee() throws Exception {
		mvc.perform(post("/enseignant/essai").with(en(Role.ENSEIGNANT))).andExpect(status().isForbidden());
		mvc.perform(post("/enseignant/essai").with(en(Role.ENSEIGNANT)).with(csrf())).andExpect(status().isOk());

		mvc.perform(post("/api/etudiant/essai").with(en(Role.ETUDIANT)))
			.andExpect(status().isForbidden())
			.andExpect(jsonPath("$.detail").value("Vous n'avez pas accès à cette ressource."));
		// fetch envoie le jeton dans un en-tête, et non dans le corps.
		mvc.perform(post("/api/etudiant/essai").with(en(Role.ETUDIANT)).with(csrf().asHeader()))
			.andExpect(status().isOk());
	}

	@Test
	void uneEcritureApresExpirationInviteASeReconnecter() throws Exception {
		mvc.perform(post("/enseignant/essai")).andExpect(redirectedUrl("/connexion?expiree"));
		mvc.perform(post("/api/etudiant/essai"))
			.andExpect(status().isUnauthorized())
			.andExpect(jsonPath("$.detail").value("Votre session a expiré : reconnectez-vous."));
	}

	@Test
	void unEnseignantNOuvreQueLesStagesDeSesEtudiants() throws Exception {
		String url = "/enseignant/essai/stages/" + stage.getId();

		mvc.perform(get(url).with(en(Role.ENSEIGNANT)))
			.andExpect(status().isOk())
			.andExpect(content().string("Sujet d'Ali"));
		mvc.perform(get(url).with(user(new UtilisateurConnecte(autreEnseignant)))).andExpect(status().isForbidden());
	}

	@Test
	void unEtudiantNeSupprimeQueSesLivrables() throws Exception {
		Long livrableId = livrableService
			.deposer(etudiant.getId(), new LivrableRequete("Rapport", "Version 1", null))
			.id();
		String url = "/api/etudiant/essai/livrables/" + livrableId;

		mvc.perform(delete(url).with(user(new UtilisateurConnecte(autreEtudiant))).with(csrf().asHeader()))
			.andExpect(status().isForbidden())
			.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
			.andExpect(jsonPath("$.detail").value("Ce stage n'est pas le vôtre."));
		assertThat(livrables.existsById(livrableId)).isTrue();

		mvc.perform(delete(url).with(en(Role.ETUDIANT)).with(csrf().asHeader())).andExpect(status().isOk());
		assertThat(livrables.existsById(livrableId)).isFalse();
	}

}
