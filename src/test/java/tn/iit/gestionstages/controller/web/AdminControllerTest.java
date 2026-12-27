package tn.iit.gestionstages.controller.web;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;

import tn.iit.gestionstages.controller.ContexteWeb;

class AdminControllerTest extends ContexteWeb {

	@Test
	void lAccueilSignaleLesAffectationsManquantes() throws Exception {
		mvc.perform(get("/admin").with(en(admin)))
			.andExpect(status().isOk())
			.andExpect(content().string(containsString("Étudiants à affecter à un encadrant : <strong>1</strong>")))
			.andExpect(content().string(containsString("Étudiants encore sans stage : <strong>1</strong>")));
	}

	@Test
	void leMenuDependDuRole() throws Exception {
		mvc.perform(get("/admin").with(en(admin)))
			.andExpect(content().string(containsString("href=\"/admin/entreprises\"")))
			.andExpect(content().string(containsString("Nadia Admin")))
			.andExpect(content().string(not(containsString("Mes étudiants"))));
	}

	@Test
	void lesAutresRolesSontRefuses() throws Exception {
		mvc.perform(get("/admin").with(en(encadrant))).andExpect(status().isForbidden());
		mvc.perform(get("/admin").with(en(ali))).andExpect(status().isForbidden());
	}

}
