package tn.iit.gestionstages.controller.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import tn.iit.gestionstages.controller.ContexteWeb;
import tn.iit.gestionstages.entity.Entreprise;

class AdminEntrepriseControllerTest extends ContexteWeb {

	private static MockHttpServletRequestBuilder formulaire(String url, String nom, String ville) {
		return envoyer(url).param("nom", nom)
			.param("secteurActivite", "Informatique")
			.param("adresse", "")
			.param("ville", ville)
			.param("email", "")
			.param("telephone", "");
	}

	@Test
	void listeLesEntreprisesEnEchappantLeurNom() throws Exception {
		entreprises.save(new Entreprise("<script>alert(1)</script>", "Test", "Tunis"));

		mvc.perform(get("/admin/entreprises").with(en(admin)))
			.andExpect(status().isOk())
			.andExpect(content().string(containsString("Telnet")))
			.andExpect(content().string(containsString("&lt;script&gt;alert(1)&lt;/script&gt;")));
	}

	@Test
	void ajouteUneEntreprisePuisRedirige() throws Exception {
		mvc.perform(get("/admin/entreprises/nouvelle").with(en(admin))).andExpect(status().isOk());

		mvc.perform(formulaire("/admin/entreprises", "Vermeg", "Tunis").with(en(admin)))
			.andExpect(redirectedUrl("/admin/entreprises"))
			.andExpect(flash().attribute("succes", "Entreprise ajoutée."));

		assertThat(entreprises.existsByNomIgnoreCase("Vermeg")).isTrue();
	}

	@Test
	void afficheLesErreursPresDesChampsEtConserveLaSaisie() throws Exception {
		mvc.perform(formulaire("/admin/entreprises", "Vermeg", " ").with(en(admin)))
			.andExpect(status().isOk())
			.andExpect(model().attributeHasFieldErrors("formulaire", "ville"))
			.andExpect(content().string(containsString("id=\"ville-erreur\">Ce champ est obligatoire.")))
			.andExpect(content().string(containsString("value=\"Vermeg\"")));
		mvc.perform(formulaire("/admin/entreprises", "TELNET", "Sfax").with(en(admin)))
			.andExpect(status().isOk())
			.andExpect(content().string(containsString("id=\"nom-erreur\">Une entreprise porte déjà ce nom.")));
	}

	@Test
	void modifieUneEntreprise() throws Exception {
		mvc.perform(get("/admin/entreprises/{id}/modifier", entreprise.getId()).with(en(admin)))
			.andExpect(status().isOk())
			.andExpect(content().string(containsString("value=\"Sfax\"")));

		mvc.perform(formulaire("/admin/entreprises/" + entreprise.getId(), "Telnet", "Tunis").with(en(admin)))
			.andExpect(redirectedUrl("/admin/entreprises"))
			.andExpect(flash().attribute("succes", "Entreprise modifiée."));

		assertThat(entreprise.getVille()).isEqualTo("Tunis");
	}

	@Test
	void neSupprimeQuUneEntrepriseSansStage() throws Exception {
		Entreprise libre = entreprises.save(new Entreprise("Libre", "Test", "Tunis"));

		mvc.perform(envoyer("/admin/entreprises/{id}/supprimer", entreprise.getId()).with(en(admin)))
			.andExpect(redirectedUrl("/admin/entreprises"))
			.andExpect(flash().attribute("erreur",
					"Cette entreprise accueille des stages : elle ne peut pas être supprimée."));
		mvc.perform(envoyer("/admin/entreprises/{id}/supprimer", libre.getId()).with(en(admin)))
			.andExpect(flash().attribute("succes", "Entreprise supprimée."));

		assertThat(entreprises.existsById(entreprise.getId())).isTrue();
		assertThat(entreprises.existsById(libre.getId())).isFalse();
	}

	@Test
	void uneEntrepriseInconnueDonneUnePage404() throws Exception {
		mvc.perform(get("/admin/entreprises/{id}/modifier", INCONNU).with(en(admin)))
			.andExpect(status().isNotFound())
			.andExpect(content().string(containsString("Cette entreprise n&#39;existe pas.")));
	}

	@Test
	void lesAutresRolesSontRefuses() throws Exception {
		mvc.perform(get("/admin/entreprises").with(en(encadrant))).andExpect(status().isForbidden());
		mvc.perform(envoyer("/admin/entreprises/{id}/supprimer", entreprise.getId()).with(en(ali)))
			.andExpect(status().isForbidden());
	}

}
