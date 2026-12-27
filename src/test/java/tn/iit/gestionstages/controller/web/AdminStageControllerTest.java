package tn.iit.gestionstages.controller.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import tn.iit.gestionstages.controller.ContexteWeb;
import tn.iit.gestionstages.entity.Stage;
import tn.iit.gestionstages.entity.StatutStage;

class AdminStageControllerTest extends ContexteWeb {

	private MockHttpServletRequestBuilder formulaire(String url, String debut, String fin) {
		return envoyer(url).param("sujet", "Portail interne")
			.param("description", "")
			.param("dateDebut", debut)
			.param("dateFin", fin)
			.param("entrepriseId", entreprise.getId().toString())
			.param("nomTuteur", "")
			.param("emailTuteur", "");
	}

	private Stage stagePlanifie() {
		return stages.save(new Stage("Sujet d'Omar", LocalDate.of(2027, 2, 1), LocalDate.of(2027, 5, 31), omar,
				entreprise));
	}

	@Test
	void listeLesStages() throws Exception {
		mvc.perform(get("/admin/stages").with(en(admin)))
			.andExpect(status().isOk())
			.andExpect(content().string(containsString("Sujet d&#39;Ali")))
			.andExpect(content().string(containsString("01/02/2027 – 31/05/2027")));
	}

	@Test
	void afficheLeDossierComplet() throws Exception {
		mvc.perform(get("/admin/stages/{id}", stageAli.getId()).with(en(admin)))
			.andExpect(status().isOk())
			.andExpect(content().string(containsString("Mohamed Zayani")))
			.andExpect(content().string(containsString("5. Préparation de la soutenance")))
			.andExpect(content().string(containsString("Aucune observation pour le moment.")))
			.andExpect(content().string(containsString("Terminer le stage")));
	}

	@Test
	void creeUnStagePuisRedirige() throws Exception {
		mvc.perform(get("/admin/stages/nouveau").with(en(admin)))
			.andExpect(status().isOk())
			.andExpect(content().string(containsString("Omar Belhadj (MAT-3)")))
			.andExpect(content().string(not(containsString("Ali Salah"))));

		mvc.perform(formulaire("/admin/stages", "2027-02-01", "2027-05-31")
			.param("etudiantId", omar.getId().toString())
			.with(en(admin)))
			.andExpect(redirectedUrl("/admin/stages"))
			.andExpect(flash().attribute("succes", "Stage créé."));

		assertThat(stages.existsByEtudiantId(omar.getId())).isTrue();
	}

	@Test
	void afficheLesErreursPresDesChampsEtConserveLaSaisie() throws Exception {
		mvc.perform(formulaire("/admin/stages", "2027-05-31", "2027-02-01").param("etudiantId", "").with(en(admin)))
			.andExpect(status().isOk())
			.andExpect(model().attributeHasFieldErrors("formulaire", "etudiantId", "periodeValide"))
			.andExpect(content().string(containsString("La date de fin doit suivre la date de début.")))
			.andExpect(content().string(containsString("value=\"2027-05-31\"")))
			.andExpect(content().string(containsString("value=\"Portail interne\"")));
	}

	@Test
	void uneDateIllisibleConserveAussiLaSaisie() throws Exception {
		mvc.perform(formulaire("/admin/stages", "demain", "2027-02-01").with(en(admin)))
			.andExpect(status().isOk())
			.andExpect(content().string(containsString("id=\"dateDebut-erreur\">Valeur non valide.")))
			.andExpect(content().string(containsString("value=\"Portail interne\"")));
	}

	@Test
	void sansAucunEtudiantLeMessageResteExact() throws Exception {
		stages.deleteAll();
		utilisateurs.deleteAll(List.of(ali, mia, omar));

		mvc.perform(get("/admin/stages/nouveau").with(en(admin)))
			.andExpect(status().isOk())
			.andExpect(content().string(containsString("Aucun étudiant sans stage pour le moment.")))
			.andExpect(content().string(not(containsString("Tous les étudiants ont déjà un stage."))));
	}

	@Test
	void refuseUnSecondStagePourLeMemeEtudiant() throws Exception {
		mvc.perform(formulaire("/admin/stages", "2027-02-01", "2027-05-31").param("etudiantId", ali.getId().toString())
			.with(en(admin)))
			.andExpect(status().isOk())
			.andExpect(content().string(containsString("id=\"etudiantId-erreur\">Cet étudiant a déjà un stage.")));
	}

	@Test
	void modifieUnStage() throws Exception {
		String url = "/admin/stages/" + stageAli.getId();
		mvc.perform(get(url + "/modifier").with(en(admin)))
			.andExpect(status().isOk())
			.andExpect(content().string(containsString("value=\"2027-02-01\"")))
			.andExpect(content().string(containsString("Ali Salah (MAT-1)")));

		mvc.perform(formulaire(url, "2027-02-01", "").with(en(admin)))
			.andExpect(status().isOk())
			.andExpect(content().string(containsString("id=\"dateFin-erreur\">Ce champ est obligatoire.")));
		mvc.perform(formulaire(url, "2027-02-01", "2027-06-30").with(en(admin)))
			.andExpect(redirectedUrl(url))
			.andExpect(flash().attribute("succes", "Stage modifié."));

		assertThat(stageAli.getDateFin()).isEqualTo(LocalDate.of(2027, 6, 30));
	}

	@Test
	void demarreUnStageSeulementAvecUnEncadrant() throws Exception {
		Stage stage = stagePlanifie();
		String url = "/admin/stages/" + stage.getId();

		mvc.perform(envoyer(url + "/statut").param("statut", "EN_COURS").with(en(admin)))
			.andExpect(redirectedUrl(url))
			.andExpect(flash().attribute("erreur", "Affectez d'abord un encadrant actif à l'étudiant."));
		omar.setEncadrant(encadrant);
		mvc.perform(envoyer(url + "/statut").param("statut", "EN_COURS").with(en(admin)))
			.andExpect(flash().attribute("succes", "Le stage est maintenant à l'état « En cours »."));

		assertThat(stage.getStatut()).isEqualTo(StatutStage.EN_COURS);
	}

	@Test
	void neSupprimeQuUnStagePlanifie() throws Exception {
		Stage stage = stagePlanifie();

		mvc.perform(envoyer("/admin/stages/{id}/supprimer", stageAli.getId()).with(en(admin)))
			.andExpect(redirectedUrl("/admin/stages"))
			.andExpect(flash().attribute("erreur",
					"Seul un stage planifié peut être supprimé : le suivi serait perdu."));
		mvc.perform(envoyer("/admin/stages/{id}/supprimer", stage.getId()).with(en(admin)))
			.andExpect(flash().attribute("succes", "Stage supprimé."));

		assertThat(stages.existsById(stageAli.getId())).isTrue();
		assertThat(stages.existsById(stage.getId())).isFalse();
	}

	@Test
	void unStageInconnuDonneUnePage404() throws Exception {
		mvc.perform(get("/admin/stages/{id}", INCONNU).with(en(admin)))
			.andExpect(status().isNotFound())
			.andExpect(content().string(containsString("Ce stage n&#39;existe pas.")));
	}

	@Test
	void lesAutresRolesSontRefuses() throws Exception {
		mvc.perform(get("/admin/stages/{id}", stageAli.getId()).with(en(encadrant))).andExpect(status().isForbidden());
		mvc.perform(envoyer("/admin/stages/{id}/statut", stageAli.getId()).param("statut", "TERMINE").with(en(ali)))
			.andExpect(status().isForbidden());
	}

}
