package tn.iit.gestionstages.controller.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import tn.iit.gestionstages.controller.ContexteWeb;
import tn.iit.gestionstages.entity.Reunion;
import tn.iit.gestionstages.entity.StatutReunion;
import tn.iit.gestionstages.entity.StatutStage;
import tn.iit.gestionstages.repository.ReunionRepository;

class ReunionControllerTest extends ContexteWeb {

	@Autowired
	private ReunionRepository reunions;

	private String dossierAli;

	private Reunion reunion;

	@BeforeEach
	void planifierUneReunion() {
		dossierAli = "/enseignant/stages/" + stageAli.getId();
		reunion = reunions
			.save(new Reunion(stageAli, LocalDateTime.of(2027, 3, 1, 10, 0, 42, 123_456_789), "Salle B12", "Cadrage"));
	}

	private static MockHttpServletRequestBuilder formulaire(String url, String dateHeure, String lieu) {
		return envoyer(url).param("dateHeure", dateHeure)
			.param("lieu", lieu)
			.param("ordreDuJour", "Point d'avancement")
			.param("compteRendu", "")
			.param("statut", "TENUE");
	}

	@Test
	void planifieUneReunionPuisRedirige() throws Exception {
		mvc.perform(get(dossierAli + "/reunions/nouvelle").with(en(encadrant)))
			.andExpect(status().isOk())
			.andExpect(content().string(containsString("Ali Salah – Sujet d&#39;Ali")));

		mvc.perform(formulaire(dossierAli + "/reunions", "2027-03-15T14:30", "Salle A1").with(en(encadrant)))
			.andExpect(redirectedUrl(dossierAli))
			.andExpect(flash().attribute("succes", "Réunion ajoutée."));

		assertThat(reunions.findByStageIdOrderByDateHeureDesc(stageAli.getId())).hasSize(2)
			.first()
			.returns(LocalDateTime.of(2027, 3, 15, 14, 30), nouvelle -> nouvelle.getDateHeure());
	}

	@Test
	void afficheLesErreursPresDesChampsEtConserveLaSaisie() throws Exception {
		mvc.perform(formulaire(dossierAli + "/reunions", "", "Salle A1").with(en(encadrant)))
			.andExpect(status().isOk())
			.andExpect(content().string(containsString("id=\"dateHeure-erreur\">Ce champ est obligatoire.")))
			.andExpect(content().string(containsString("value=\"Salle A1\"")));
		mvc.perform(formulaire(dossierAli + "/reunions", "demain", "Salle A1").with(en(encadrant)))
			.andExpect(status().isOk())
			.andExpect(content().string(containsString("id=\"dateHeure-erreur\">Valeur non valide.")))
			.andExpect(content().string(containsString("value=\"Salle A1\"")));
	}

	@Test
	void modifieUneReunion() throws Exception {
		String url = "/enseignant/reunions/" + reunion.getId();
		// Un champ datetime-local resterait vide si la valeur contenait des fractions de seconde.
		mvc.perform(get(url + "/modifier").with(en(encadrant)))
			.andExpect(status().isOk())
			.andExpect(content().string(containsString("value=\"2027-03-01T10:00\"")));

		mvc.perform(formulaire(url, "2027-03-02T09:00", " ").with(en(encadrant)))
			.andExpect(status().isOk())
			.andExpect(content().string(containsString("action=\"" + url + "\"")))
			.andExpect(content().string(containsString("id=\"lieu-erreur\">Ce champ est obligatoire.")));
		mvc.perform(formulaire(url, "2027-03-02T09:00", "Salle C3").with(en(encadrant)))
			.andExpect(redirectedUrl(dossierAli))
			.andExpect(flash().attribute("succes", "Réunion modifiée."));

		assertThat(reunion.getLieu()).isEqualTo("Salle C3");
		assertThat(reunion.getStatut()).isEqualTo(StatutReunion.TENUE);
	}

	@Test
	void supprimeUneReunion() throws Exception {
		mvc.perform(envoyer("/enseignant/reunions/{id}/supprimer", reunion.getId()).with(en(encadrant)))
			.andExpect(redirectedUrl(dossierAli))
			.andExpect(flash().attribute("succes", "Réunion supprimée."));

		assertThat(reunions.existsById(reunion.getId())).isFalse();
	}

	@Test
	void leSuiviDUnStageTermineEstFige() throws Exception {
		stageAli.setStatut(StatutStage.TERMINE);

		mvc.perform(formulaire(dossierAli + "/reunions", "2027-03-15T14:30", "Salle A1").with(en(encadrant)))
			.andExpect(status().isOk())
			.andExpect(content().string(containsString("modifiable que pendant un stage en cours.")))
			.andExpect(content().string(containsString("value=\"Salle A1\"")));
		mvc.perform(envoyer("/enseignant/reunions/{id}/supprimer", reunion.getId()).with(en(encadrant)))
			.andExpect(redirectedUrl(dossierAli))
			.andExpect(flash().attributeExists("erreur"));

		assertThat(reunions.count()).isEqualTo(1);
	}

	@Test
	void lesReunionsDUnAutreEnseignantSontRefusees() throws Exception {
		String url = "/enseignant/reunions/" + reunion.getId();

		mvc.perform(get(url + "/modifier").with(en(autreEnseignant))).andExpect(status().isForbidden());
		mvc.perform(formulaire(url, "2027-03-02T09:00", "Salle C3").with(en(autreEnseignant)))
			.andExpect(status().isForbidden());
		mvc.perform(envoyer(url + "/supprimer").with(en(autreEnseignant))).andExpect(status().isForbidden());
		mvc.perform(get(dossierAli + "/reunions/nouvelle").with(en(autreEnseignant)))
			.andExpect(status().isForbidden());

		assertThat(reunion.getLieu()).isEqualTo("Salle B12");
	}

	@Test
	void uneReunionInconnueDonneUnePage404() throws Exception {
		mvc.perform(get("/enseignant/reunions/{id}/modifier", INCONNU).with(en(encadrant)))
			.andExpect(status().isNotFound())
			.andExpect(content().string(containsString("Cette réunion n&#39;existe pas.")));
	}

	@Test
	void lesAutresRolesSontRefuses() throws Exception {
		mvc.perform(get("/enseignant/reunions/{id}/modifier", reunion.getId()).with(en(admin)))
			.andExpect(status().isForbidden());
		mvc.perform(envoyer("/enseignant/reunions/{id}/supprimer", reunion.getId()).with(en(ali)))
			.andExpect(status().isForbidden());
	}

}
