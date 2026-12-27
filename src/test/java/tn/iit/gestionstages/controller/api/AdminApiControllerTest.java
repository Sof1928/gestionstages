package tn.iit.gestionstages.controller.api;

import static org.springframework.http.MediaType.APPLICATION_PROBLEM_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;

import tn.iit.gestionstages.controller.ContexteWeb;

class AdminApiControllerTest extends ContexteWeb {

	@Test
	void calculeLesStatistiquesDesStages() throws Exception {
		stageAli.getEtapes().getFirst().valider(null);

		mvc.perform(get("/api/admin/statistiques").with(en(admin)))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.nombreEtudiants").value(3))
			.andExpect(jsonPath("$.nombreStages").value(2))
			.andExpect(jsonPath("$.etudiantsSansStage").value(1))
			.andExpect(jsonPath("$.etudiantsSansEncadrant").value(1))
			.andExpect(jsonPath("$.progressionMoyenne").value(10))
			.andExpect(jsonPath("$.stagesParStatut[1].libelle").value("En cours"))
			.andExpect(jsonPath("$.stagesParStatut[1].nombre").value(2))
			.andExpect(jsonPath("$.stagesParEntreprise[0].libelle").value("Telnet"));
	}

	@Test
	void uneAdresseInconnueDonne404EnJson() throws Exception {
		mvc.perform(get("/api/admin/inconnu").with(en(admin)))
			.andExpect(status().isNotFound())
			.andExpect(content().contentTypeCompatibleWith(APPLICATION_PROBLEM_JSON));
	}

	@Test
	void unVisiteurRecoit401EtLesAutresRoles403() throws Exception {
		mvc.perform(get("/api/admin/statistiques")).andExpect(status().isUnauthorized());
		mvc.perform(get("/api/admin/statistiques").with(en(encadrant))).andExpect(status().isForbidden());
		mvc.perform(get("/api/admin/statistiques").with(en(ali))).andExpect(status().isForbidden());
	}

}
