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
import tn.iit.gestionstages.entity.Enseignant;

class AdminEnseignantControllerTest extends ContexteWeb {

	private static MockHttpServletRequestBuilder formulaire(String url, String email, String motDePasse,
			String specialite) {
		return envoyer(url).param("nom", "Trabelsi")
			.param("prenom", "Sami")
			.param("email", email)
			.param("motDePasse", motDePasse)
			.param("specialite", specialite);
	}

	@Test
	void listeLesEnseignants() throws Exception {
		mvc.perform(get("/admin/enseignants").with(en(admin)))
			.andExpect(status().isOk())
			.andExpect(content().string(containsString("Mohamed Zayani")))
			.andExpect(content().string(containsString("encadrant@iit.tn")));
	}

	@Test
	void ajouteUnEnseignantPuisRedirige() throws Exception {
		mvc.perform(get("/admin/enseignants/nouveau").with(en(admin))).andExpect(status().isOk());

		mvc.perform(formulaire("/admin/enseignants", "sami@iit.tn", "motdepasse", "Réseaux").with(en(admin)))
			.andExpect(redirectedUrl("/admin/enseignants"))
			.andExpect(flash().attribute("succes", "Enseignant ajouté."));

		assertThat(utilisateurs.findByEmail("sami@iit.tn")).isPresent();
	}

	@Test
	void afficheLesErreursPresDesChampsEtConserveLaSaisie() throws Exception {
		mvc.perform(formulaire("/admin/enseignants", "sami@iit.tn", "court", "").with(en(admin)))
			.andExpect(status().isOk())
			.andExpect(model().attributeHasFieldErrors("formulaire", "motDePasse", "specialite"))
			.andExpect(content().string(containsString("doit contenir au moins 8 caractères")))
			.andExpect(content().string(containsString("value=\"sami@iit.tn\"")));
		mvc.perform(formulaire("/admin/enseignants", "encadrant@iit.tn", "motdepasse", "Réseaux").with(en(admin)))
			.andExpect(status().isOk())
			.andExpect(content().string(containsString("id=\"email-erreur\">Cet email est déjà utilisé.")));
	}

	@Test
	void modifieUnEnseignant() throws Exception {
		mvc.perform(get("/admin/enseignants/{id}/modifier", encadrant.getId()).with(en(admin)))
			.andExpect(status().isOk())
			.andExpect(content().string(containsString("value=\"Spring\"")));

		mvc.perform(formulaire("/admin/enseignants/" + encadrant.getId(), "encadrant@iit.tn", "", "Cloud")
			.with(en(admin)))
			.andExpect(redirectedUrl("/admin/enseignants"))
			.andExpect(flash().attribute("succes", "Enseignant modifié."));

		assertThat(encadrant.getSpecialite()).isEqualTo("Cloud");
	}

	@Test
	void desactiveUnCompte() throws Exception {
		mvc.perform(envoyer("/admin/enseignants/{id}/activation", encadrant.getId()).param("actif", "false")
			.with(en(admin))).andExpect(redirectedUrl("/admin/enseignants"));

		assertThat(encadrant.isActif()).isFalse();
	}

	@Test
	void neSupprimeQuUnEnseignantSansEtudiant() throws Exception {
		Enseignant disponible = utilisateurs.save(new Enseignant("Libre", "Hedi", "hedi@iit.tn", "x", "Web"));

		mvc.perform(envoyer("/admin/enseignants/{id}/supprimer", encadrant.getId()).with(en(admin)))
			.andExpect(redirectedUrl("/admin/enseignants"))
			.andExpect(flash().attribute("erreur",
					"Cet enseignant encadre des étudiants : affectez-les d'abord à un autre."));
		mvc.perform(envoyer("/admin/enseignants/{id}/supprimer", disponible.getId()).with(en(admin)))
			.andExpect(flash().attribute("succes", "Enseignant supprimé."));

		assertThat(utilisateurs.existsById(disponible.getId())).isFalse();
	}

	@Test
	void unEnseignantInconnuDonneUnePage404() throws Exception {
		mvc.perform(get("/admin/enseignants/{id}/modifier", INCONNU).with(en(admin)))
			.andExpect(status().isNotFound())
			.andExpect(content().string(containsString("Cet enseignant n&#39;existe pas.")));
	}

	@Test
	void lesAutresRolesSontRefuses() throws Exception {
		mvc.perform(get("/admin/enseignants").with(en(encadrant))).andExpect(status().isForbidden());
		mvc.perform(formulaire("/admin/enseignants", "sami@iit.tn", "motdepasse", "Réseaux").with(en(ali)))
			.andExpect(status().isForbidden());
	}

}
