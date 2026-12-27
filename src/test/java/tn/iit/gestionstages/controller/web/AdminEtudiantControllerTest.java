package tn.iit.gestionstages.controller.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import tn.iit.gestionstages.controller.ContexteWeb;

class AdminEtudiantControllerTest extends ContexteWeb {

	private static MockHttpServletRequestBuilder formulaire(String url, String email, String motDePasse,
			String matricule) {
		return envoyer(url).param("nom", "Gharbi")
			.param("prenom", "Yasmine")
			.param("email", email)
			.param("motDePasse", motDePasse)
			.param("matricule", matricule)
			.param("filiere", "Informatique")
			.param("niveau", "3e année");
	}

	@Test
	void listeLesEtudiantsAvecLeurEncadrant() throws Exception {
		mvc.perform(get("/admin/etudiants").with(en(admin)))
			.andExpect(status().isOk())
			.andExpect(content().string(containsString("Ali Salah")))
			.andExpect(content().string(containsString("Mohamed Zayani")))
			.andExpect(content().string(containsString("Non affecté")))
			.andExpect(content().string(containsString("data-confirmation=\"Supprimer définitivement Omar Belhadj ?\"")));
	}

	@Test
	void ajouteUnEtudiantPuisRedirige() throws Exception {
		mvc.perform(get("/admin/etudiants/nouveau").with(en(admin)))
			.andExpect(status().isOk())
			.andExpect(content().string(containsString("action=\"/admin/etudiants\"")));

		mvc.perform(formulaire("/admin/etudiants", "yasmine@iit.tn", "motdepasse", "MAT-9").with(en(admin)))
			.andExpect(redirectedUrl("/admin/etudiants"))
			.andExpect(flash().attribute("succes", "Étudiant ajouté."));

		assertThat(utilisateurs.findByEmail("yasmine@iit.tn")).isPresent();
	}

	@Test
	void afficheLesErreursPresDesChampsEtConserveLaSaisie() throws Exception {
		mvc.perform(formulaire("/admin/etudiants", "pas-un-email", "", "MAT-9").with(en(admin)))
			.andExpect(status().isOk())
			.andExpect(model().attributeHasFieldErrors("formulaire", "email", "motDePasse"))
			.andExpect(content().string(containsString("id=\"email-erreur\">Cette adresse email n&#39;est pas valide.")))
			.andExpect(content().string(containsString("id=\"motDePasse-erreur\">Ce champ est obligatoire.")))
			.andExpect(content().string(containsString("value=\"pas-un-email\"")))
			.andExpect(content().string(containsString("value=\"Yasmine\"")));
	}

	@Test
	void signaleUnMatriculeDejaUtilisePresDuChamp() throws Exception {
		mvc.perform(formulaire("/admin/etudiants", "yasmine@iit.tn", "motdepasse", "MAT-1").with(en(admin)))
			.andExpect(status().isOk())
			.andExpect(content().string(containsString("id=\"matricule-erreur\">Ce matricule est déjà utilisé.")))
			// Le mot de passe saisi n'est jamais renvoyé au navigateur.
			.andExpect(content().string(not(containsString("value=\"motdepasse\""))));
	}

	@Test
	void modifieUnEtudiantSansChangerSonMotDePasse() throws Exception {
		mvc.perform(get("/admin/etudiants/{id}/modifier", ali.getId()).with(en(admin)))
			.andExpect(status().isOk())
			.andExpect(content().string(containsString("action=\"/admin/etudiants/" + ali.getId() + "\"")))
			.andExpect(content().string(containsString("value=\"MAT-1\"")));

		mvc.perform(formulaire("/admin/etudiants/" + ali.getId(), "nouveau@iit.tn", "", "MAT-1").with(en(admin)))
			.andExpect(redirectedUrl("/admin/etudiants"))
			.andExpect(flash().attribute("succes", "Étudiant modifié."));

		assertThat(ali.getEmail()).isEqualTo("nouveau@iit.tn");
		assertThat(ali.getMotDePasse()).isEqualTo("x");
	}

	@Test
	void affecteUnEncadrant() throws Exception {
		String url = "/admin/etudiants/" + omar.getId() + "/encadrant";
		mvc.perform(get(url).with(en(admin)))
			.andExpect(status().isOk())
			.andExpect(content().string(containsString("Mohamed Zayani – Spring")));

		mvc.perform(envoyer(url).param("enseignantId", "").with(en(admin)))
			.andExpect(status().isOk())
			.andExpect(content().string(containsString("id=\"enseignantId-erreur\">Ce champ est obligatoire.")));
		assertThat(omar.getEncadrant()).isNull();

		mvc.perform(envoyer(url).param("enseignantId", encadrant.getId().toString()).with(en(admin)))
			.andExpect(redirectedUrl("/admin/etudiants"))
			.andExpect(flash().attribute("succes", "Encadrant affecté."));
		assertThat(omar.getEncadrant()).isEqualTo(encadrant);
	}

	@Test
	void refuseUnEncadrantDesactive() throws Exception {
		encadrant.setActif(false);

		mvc.perform(envoyer("/admin/etudiants/{id}/encadrant", omar.getId())
			.param("enseignantId", encadrant.getId().toString())
			.with(en(admin)))
			.andExpect(status().isOk())
			.andExpect(content().string(containsString("Le compte de cet enseignant est désactivé.")));
	}

	@Test
	void desactiveUnCompte() throws Exception {
		mvc.perform(envoyer("/admin/etudiants/{id}/activation", ali.getId()).param("actif", "false").with(en(admin)))
			.andExpect(redirectedUrl("/admin/etudiants"))
			.andExpect(flash().attribute("succes", "Compte désactivé."));

		assertThat(ali.isActif()).isFalse();
	}

	@Test
	void neSupprimeQuUnEtudiantSansStage() throws Exception {
		mvc.perform(envoyer("/admin/etudiants/{id}/supprimer", ali.getId()).with(en(admin)))
			.andExpect(redirectedUrl("/admin/etudiants"))
			.andExpect(flash().attribute("erreur",
					"Cet étudiant a un stage : désactivez son compte au lieu de le supprimer."));
		mvc.perform(envoyer("/admin/etudiants/{id}/supprimer", omar.getId()).with(en(admin)))
			.andExpect(flash().attribute("succes", "Étudiant supprimé."));

		assertThat(utilisateurs.existsById(ali.getId())).isTrue();
		assertThat(utilisateurs.existsById(omar.getId())).isFalse();
	}

	@Test
	void unEtudiantInconnuDonneUnePage404() throws Exception {
		mvc.perform(get("/admin/etudiants/{id}/modifier", INCONNU).with(en(admin)))
			.andExpect(status().isNotFound())
			.andExpect(content().string(containsString("Cet étudiant n&#39;existe pas.")));
		mvc.perform(envoyer("/admin/etudiants/{id}/supprimer", INCONNU).with(en(admin)))
			.andExpect(status().isNotFound());
	}

	@Test
	void lesAutresRolesEtLesRequetesSansJetonSontRefuses() throws Exception {
		mvc.perform(get("/admin/etudiants").with(en(ali))).andExpect(status().isForbidden());
		mvc.perform(envoyer("/admin/etudiants/{id}/supprimer", omar.getId()).with(en(encadrant)))
			.andExpect(status().isForbidden());
		mvc.perform(post("/admin/etudiants/{id}/supprimer", omar.getId()).with(en(admin)))
			.andExpect(status().isForbidden());

		assertThat(utilisateurs.existsById(omar.getId())).isTrue();
	}

}
