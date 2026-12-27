package tn.iit.gestionstages.controller.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.http.MediaType.APPLICATION_PROBLEM_JSON;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import tn.iit.gestionstages.controller.ContexteWeb;
import tn.iit.gestionstages.entity.Etape;
import tn.iit.gestionstages.entity.Livrable;
import tn.iit.gestionstages.entity.Observation;
import tn.iit.gestionstages.entity.Reunion;
import tn.iit.gestionstages.entity.StatutEtape;
import tn.iit.gestionstages.entity.StatutStage;
import tn.iit.gestionstages.entity.TypeObservation;
import tn.iit.gestionstages.repository.LivrableRepository;
import tn.iit.gestionstages.repository.ObservationRepository;
import tn.iit.gestionstages.repository.ReunionRepository;

class EtudiantApiControllerTest extends ContexteWeb {

	private static final LocalDateTime DATE = LocalDateTime.of(2027, 3, 1, 10, 0);

	private static final String AVANCEMENT = """
			{"pourcentage": 60, "description": "Maquettes terminées"}""";

	private static final String LIVRABLE = """
			{"titre": "Rapport", "description": "", "url": "https://example.org/rapport"}""";

	@Autowired
	private LivrableRepository livrables;

	@Autowired
	private ObservationRepository observations;

	@Autowired
	private ReunionRepository reunions;

	private Etape cadrage;

	private Livrable livrableAli;

	@BeforeEach
	void deposerUnLivrable() {
		cadrage = stageAli.getEtapes().getFirst();
		livrableAli = livrables.save(new Livrable(stageAli, "Conception", "Diagrammes", null, DATE));
	}

	/** Comme fetch : le corps est en JSON et le jeton CSRF dans un en-tête. */
	private static MockHttpServletRequestBuilder envoyerJson(MockHttpServletRequestBuilder requete, String corps) {
		return requete.with(csrf().asHeader()).contentType(APPLICATION_JSON).content(corps);
	}

	@Test
	void consulteSonStageSansMotDePasse() throws Exception {
		mvc.perform(get("/api/etudiant/stage").with(en(ali)))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.sujet").value("Sujet d'Ali"))
			.andExpect(jsonPath("$.dateDebut").value("2027-02-01"))
			.andExpect(jsonPath("$.etudiant.nomEncadrant").value("Mohamed Zayani"))
			.andExpect(jsonPath("$.etapes", hasSize(5)))
			.andExpect(jsonPath("$..motDePasse").isEmpty());
	}

	@Test
	void consulteSeulementSesObservationsEtSesReunions() throws Exception {
		observations.save(new Observation(stageAli, encadrant, TypeObservation.RECOMMANDATION, "Tester plus", DATE));
		observations.save(new Observation(stageMia, autreEnseignant, TypeObservation.OBSERVATION, "Pour Mia", DATE));
		reunions.save(new Reunion(stageAli, DATE, "Salle B12", "Cadrage"));

		mvc.perform(get("/api/etudiant/observations").with(en(ali)))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$", hasSize(1)))
			.andExpect(jsonPath("$[0].contenu").value("Tester plus"))
			.andExpect(jsonPath("$[0].libelleType").value("Recommandation"))
			.andExpect(jsonPath("$[0].auteur").value("Mohamed Zayani"));
		mvc.perform(get("/api/etudiant/reunions").with(en(ali)))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$", hasSize(1)))
			.andExpect(jsonPath("$[0].lieu").value("Salle B12"));
		mvc.perform(get("/api/etudiant/reunions").with(en(mia))).andExpect(jsonPath("$", hasSize(0)));
	}

	@Test
	void declareSonAvancement() throws Exception {
		mvc.perform(envoyerJson(post("/api/etudiant/etapes/{id}/avancements", cadrage.getId()), AVANCEMENT)
			.with(en(ali)))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.pourcentage").value(60))
			.andExpect(jsonPath("$.etape").value("Cadrage du sujet"));

		assertThat(cadrage.getAvancement()).isEqualTo(60);
		mvc.perform(get("/api/etudiant/avancements").with(en(ali)))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$[0].description").value("Maquettes terminées"));
	}

	@Test
	void unAvancementInvalideDonne400AvecUnMessageParChamp() throws Exception {
		mvc.perform(envoyerJson(post("/api/etudiant/etapes/{id}/avancements", cadrage.getId()), """
				{"pourcentage": 120, "description": " "}""").with(en(ali)))
			.andExpect(status().isBadRequest())
			.andExpect(content().contentTypeCompatibleWith(APPLICATION_PROBLEM_JSON))
			.andExpect(jsonPath("$.status").value(400))
			.andExpect(jsonPath("$.erreurs.pourcentage").value("La valeur maximale est 100."))
			.andExpect(jsonPath("$.erreurs.description").value("Ce champ est obligatoire."));

		assertThat(cadrage.getStatut()).isEqualTo(StatutEtape.A_FAIRE);
	}

	@ParameterizedTest
	@ValueSource(strings = { "", "{", "{\"pourcentage\": \"beaucoup\", \"description\": \"Texte\"}" })
	void unCorpsIllisibleDonne400(String corps) throws Exception {
		mvc.perform(envoyerJson(post("/api/etudiant/etapes/{id}/avancements", cadrage.getId()), corps).with(en(ali)))
			.andExpect(status().isBadRequest())
			.andExpect(content().contentTypeCompatibleWith(APPLICATION_PROBLEM_JSON))
			.andExpect(jsonPath("$.detail").value("Le contenu envoyé est illisible."));
	}

	@Test
	void unIdentifiantQuiNEstPasUnNombreDonne400() throws Exception {
		mvc.perform(envoyerJson(post("/api/etudiant/etapes/abc/avancements"), AVANCEMENT).with(en(ali)))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.detail").value("L'adresse demandée n'est pas valide."));
	}

	@Test
	void uneEtapeValideeOuUnStageTermineDonnent409() throws Exception {
		cadrage.valider(DATE);
		mvc.perform(envoyerJson(post("/api/etudiant/etapes/{id}/avancements", cadrage.getId()), AVANCEMENT)
			.with(en(ali)))
			.andExpect(status().isConflict())
			.andExpect(content().contentTypeCompatibleWith(APPLICATION_PROBLEM_JSON))
			.andExpect(jsonPath("$.detail").value("Cette étape est validée : son avancement ne change plus."));

		stageAli.setStatut(StatutStage.TERMINE);
		mvc.perform(envoyerJson(post("/api/etudiant/livrables"), LIVRABLE).with(en(ali)))
			.andExpect(status().isConflict())
			.andExpect(jsonPath("$.detail").value("Le suivi n'est modifiable que pendant un stage en cours."));
	}

	@Test
	void deposeModifieEtSupprimeUnLivrable() throws Exception {
		mvc.perform(envoyerJson(post("/api/etudiant/livrables"), LIVRABLE).with(en(ali)))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.url").value("https://example.org/rapport"));
		mvc.perform(get("/api/etudiant/livrables").with(en(ali)))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$", hasSize(2)));

		mvc.perform(envoyerJson(put("/api/etudiant/livrables/{id}", livrableAli.getId()), LIVRABLE).with(en(ali)))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.titre").value("Rapport"));
		assertThat(livrableAli.getUrl()).isEqualTo("https://example.org/rapport");

		mvc.perform(delete("/api/etudiant/livrables/{id}", livrableAli.getId()).with(csrf().asHeader()).with(en(ali)))
			.andExpect(status().isNoContent());
		assertThat(livrables.existsById(livrableAli.getId())).isFalse();
	}

	@Test
	void refuseUnLienDangereuxEtUnLivrableVide() throws Exception {
		mvc.perform(envoyerJson(post("/api/etudiant/livrables"), """
				{"titre": "Piège", "url": "javascript:alert(1)"}""").with(en(ali)))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.erreurs.url").value("doit commencer par http:// ou https://"));
		mvc.perform(envoyerJson(post("/api/etudiant/livrables"), """
				{"titre": "Vide"}""").with(en(ali)))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.erreurs.contenuPresent").value("Indiquez une description ou un lien."));

		assertThat(livrables.count()).isEqualTo(1);
	}

	@Test
	void neModifiePasLesDonneesDUnAutreEtudiant() throws Exception {
		mvc.perform(envoyerJson(post("/api/etudiant/etapes/{id}/avancements", cadrage.getId()), AVANCEMENT)
			.with(en(mia)))
			.andExpect(status().isForbidden())
			.andExpect(content().contentTypeCompatibleWith(APPLICATION_PROBLEM_JSON))
			.andExpect(jsonPath("$.detail").value("Ce stage n'est pas le vôtre."));
		mvc.perform(envoyerJson(put("/api/etudiant/livrables/{id}", livrableAli.getId()), LIVRABLE).with(en(mia)))
			.andExpect(status().isForbidden());
		mvc.perform(delete("/api/etudiant/livrables/{id}", livrableAli.getId()).with(csrf().asHeader()).with(en(mia)))
			.andExpect(status().isForbidden());

		assertThat(cadrage.getStatut()).isEqualTo(StatutEtape.A_FAIRE);
		assertThat(livrableAli.getTitre()).isEqualTo("Conception");
	}

	@Test
	void uneRessourceAbsenteDonne404() throws Exception {
		mvc.perform(get("/api/etudiant/stage").with(en(omar)))
			.andExpect(status().isNotFound())
			.andExpect(content().contentTypeCompatibleWith(APPLICATION_PROBLEM_JSON))
			.andExpect(jsonPath("$.detail").value("Aucun stage ne vous est attribué."));
		mvc.perform(envoyerJson(put("/api/etudiant/livrables/{id}", INCONNU), LIVRABLE).with(en(ali)))
			.andExpect(status().isNotFound())
			.andExpect(jsonPath("$.detail").value("Ce livrable n'existe pas."));
		mvc.perform(get("/api/etudiant/inconnu").with(en(ali)))
			.andExpect(status().isNotFound())
			.andExpect(content().contentTypeCompatibleWith(APPLICATION_PROBLEM_JSON))
			.andExpect(jsonPath("$.detail").value("Cette adresse n'existe pas."));
	}

	@Test
	void unVisiteurRecoit401EtUnAutreRole403() throws Exception {
		mvc.perform(get("/api/etudiant/stage")).andExpect(status().isUnauthorized());
		mvc.perform(get("/api/etudiant/stage").with(en(encadrant)))
			.andExpect(status().isForbidden())
			.andExpect(content().contentTypeCompatibleWith(APPLICATION_PROBLEM_JSON));
	}

	@Test
	void uneEcritureSansJetonCsrfEstRefusee() throws Exception {
		mvc.perform(post("/api/etudiant/livrables").contentType(APPLICATION_JSON).content(LIVRABLE).with(en(ali)))
			.andExpect(status().isForbidden());

		assertThat(livrables.count()).isEqualTo(1);
	}

}
