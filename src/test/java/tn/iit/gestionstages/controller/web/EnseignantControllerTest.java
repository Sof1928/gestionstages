package tn.iit.gestionstages.controller.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import tn.iit.gestionstages.controller.ContexteWeb;
import tn.iit.gestionstages.entity.Etape;
import tn.iit.gestionstages.entity.StatutEtape;
import tn.iit.gestionstages.entity.StatutStage;
import tn.iit.gestionstages.entity.TypeObservation;
import tn.iit.gestionstages.repository.ObservationRepository;

class EnseignantControllerTest extends ContexteWeb {

	@Autowired
	private ObservationRepository observations;

	private String dossierAli;

	private String dossierMia;

	@BeforeEach
	void preparerLesAdresses() {
		dossierAli = "/enseignant/stages/" + stageAli.getId();
		dossierMia = "/enseignant/stages/" + stageMia.getId();
	}

	@Test
	void neListeQueSesEtudiants() throws Exception {
		omar.setEncadrant(encadrant);

		mvc.perform(get("/enseignant/etudiants").with(en(encadrant)))
			.andExpect(status().isOk())
			.andExpect(content().string(containsString("Ali Salah")))
			.andExpect(content().string(containsString("href=\"" + dossierAli + "\"")))
			.andExpect(content().string(containsString("Pas encore de stage")))
			.andExpect(content().string(not(containsString("Mia Ben Amor"))));
	}

	@Test
	void afficheLeDossierDUnEtudiantAffecte() throws Exception {
		mvc.perform(get(dossierAli).with(en(encadrant)))
			.andExpect(status().isOk())
			.andExpect(content().string(containsString("Sujet d&#39;Ali")))
			.andExpect(content().string(containsString("action=\"" + dossierAli + "/observations\"")))
			.andExpect(content().string(containsString("Planifier une réunion")));
	}

	@Test
	void unStageTermineNEstPlusModifiable() throws Exception {
		stageAli.setStatut(StatutStage.TERMINE);

		mvc.perform(get(dossierAli).with(en(encadrant)))
			.andExpect(status().isOk())
			.andExpect(content().string(containsString("modifiable que pendant un stage en cours.")))
			.andExpect(content().string(not(containsString("action=\"" + dossierAli + "/observations\""))));
		mvc.perform(envoyer(dossierAli + "/observations").param("type", "OBSERVATION")
			.param("contenu", "Trop tard")
			.with(en(encadrant)))
			.andExpect(status().isOk())
			.andExpect(content().string(containsString("role=\"alert\">Le suivi n&#39;est modifiable")));
	}

	@Test
	void ajouteUneRecommandation() throws Exception {
		mvc.perform(envoyer(dossierAli + "/observations").param("type", "RECOMMANDATION")
			.param("contenu", "Ajouter des tests")
			.with(en(encadrant)))
			.andExpect(redirectedUrl(dossierAli))
			.andExpect(flash().attribute("succes", "Recommandation ajoutée."));

		assertThat(observations.findByStageIdOrderByDateCreationDesc(stageAli.getId())).singleElement()
			.returns(TypeObservation.RECOMMANDATION, observation -> observation.getType())
			.returns(encadrant, observation -> observation.getAuteur());
	}

	@Test
	void afficheLErreurPresDuChampEtConserveLaSaisie() throws Exception {
		mvc.perform(envoyer(dossierAli + "/observations").param("type", "RECOMMANDATION")
			.param("contenu", " ")
			.with(en(encadrant)))
			.andExpect(status().isOk())
			.andExpect(content().string(containsString("id=\"contenu-erreur\">Ce champ est obligatoire.")))
			.andExpect(content().string(containsString("value=\"RECOMMANDATION\" selected=\"selected\"")));
		assertThat(observations.count()).isZero();
	}

	@Test
	void valideUneEtapeDeclareeAuComplet() throws Exception {
		Etape cadrage = stageAli.getEtapes().getFirst();
		String url = dossierAli + "/etapes/" + cadrage.getId() + "/valider";
		mvc.perform(get(dossierAli).with(en(encadrant))).andExpect(content().string(not(containsString(url))));
		mvc.perform(envoyer(url).with(en(encadrant)))
			.andExpect(redirectedUrl(dossierAli))
			.andExpect(flash().attribute("erreur", "L'étudiant doit d'abord déclarer cette étape à 100 %."));

		cadrage.declarerAvancement(100);
		mvc.perform(get(dossierAli).with(en(encadrant))).andExpect(content().string(containsString(url)));
		mvc.perform(envoyer(url).with(en(encadrant))).andExpect(flash().attribute("succes", "Étape validée."));

		assertThat(cadrage.getStatut()).isEqualTo(StatutEtape.VALIDEE);
	}

	@Test
	void leDossierDUnAutreEnseignantEstRefuse() throws Exception {
		Etape etapeDeMia = stageMia.getEtapes().getFirst();
		etapeDeMia.declarerAvancement(100);

		mvc.perform(get(dossierMia).with(en(encadrant))).andExpect(status().isForbidden());
		mvc.perform(envoyer(dossierMia + "/observations").param("type", "OBSERVATION")
			.param("contenu", "Intrusion")
			.with(en(encadrant))).andExpect(status().isForbidden());
		mvc.perform(envoyer(dossierAli + "/etapes/" + etapeDeMia.getId() + "/valider").with(en(encadrant)))
			.andExpect(status().isForbidden());

		assertThat(observations.count()).isZero();
		assertThat(etapeDeMia.getStatut()).isEqualTo(StatutEtape.EN_COURS);
	}

	@Test
	void unStageOuUneEtapeInconnusDonnentUnePage404() throws Exception {
		mvc.perform(get("/enseignant/stages/{id}", INCONNU).with(en(encadrant))).andExpect(status().isNotFound());
		mvc.perform(envoyer(dossierAli + "/etapes/" + INCONNU + "/valider").with(en(encadrant)))
			.andExpect(status().isNotFound());
	}

	@Test
	void lesAutresRolesSontRefuses() throws Exception {
		mvc.perform(get("/enseignant/etudiants").with(en(admin))).andExpect(status().isForbidden());
		mvc.perform(get(dossierAli).with(en(ali))).andExpect(status().isForbidden());
	}

}
