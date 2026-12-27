package tn.iit.gestionstages.controller.api;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.BDDMockito.given;
import static org.springframework.http.MediaType.APPLICATION_PROBLEM_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import tn.iit.gestionstages.controller.ContexteWeb;
import tn.iit.gestionstages.service.StatistiquesService;

/** Erreurs impossibles à provoquer avec les vrais services : panne et requêtes simultanées. */
class ErreursRestTest extends ContexteWeb {

	@MockitoBean
	private StatistiquesService statistiques;

	@Test
	void unePanneDonne500SansDetailTechnique() throws Exception {
		given(statistiques.calculer()).willThrow(new IllegalStateException("détail secret"));

		mvc.perform(get("/api/admin/statistiques").with(en(admin)))
			.andExpect(status().isInternalServerError())
			.andExpect(content().contentTypeCompatibleWith(APPLICATION_PROBLEM_JSON))
			.andExpect(content().string(not(containsString("secret"))));
	}

	@Test
	void unConflitDetecteParLaBaseDonne409SansDetailTechnique() throws Exception {
		given(statistiques.calculer()).willThrow(new DataIntegrityViolationException("uk_secret"));

		mvc.perform(get("/api/admin/statistiques").with(en(admin)))
			.andExpect(status().isConflict())
			.andExpect(content().contentTypeCompatibleWith(APPLICATION_PROBLEM_JSON))
			.andExpect(content().string(not(containsString("secret"))));
	}

}
