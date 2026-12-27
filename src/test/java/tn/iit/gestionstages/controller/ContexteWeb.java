package tn.iit.gestionstages.controller;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;

import tn.iit.gestionstages.entity.Administrateur;
import tn.iit.gestionstages.entity.Enseignant;
import tn.iit.gestionstages.entity.Entreprise;
import tn.iit.gestionstages.entity.Etudiant;
import tn.iit.gestionstages.entity.Stage;
import tn.iit.gestionstages.entity.StatutStage;
import tn.iit.gestionstages.entity.Utilisateur;
import tn.iit.gestionstages.repository.EntrepriseRepository;
import tn.iit.gestionstages.repository.StageRepository;
import tn.iit.gestionstages.repository.UtilisateurRepository;
import tn.iit.gestionstages.security.UtilisateurConnecte;

/**
 * Application complète et base en mémoire, communes aux tests des contrôleurs. Ali est encadré et en stage ; Mia, suivie
 * par un autre enseignant, l'est aussi ; Omar n'a ni encadrant ni stage.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public abstract class ContexteWeb {

	protected static final long INCONNU = 999_999L;

	@Autowired
	protected MockMvc mvc;

	@Autowired
	protected UtilisateurRepository utilisateurs;

	@Autowired
	protected EntrepriseRepository entreprises;

	@Autowired
	protected StageRepository stages;

	protected Administrateur admin;

	protected Enseignant encadrant;

	protected Enseignant autreEnseignant;

	protected Etudiant ali;

	protected Etudiant mia;

	protected Etudiant omar;

	protected Entreprise entreprise;

	protected Stage stageAli;

	protected Stage stageMia;

	@BeforeEach
	void creerLesDonnees() {
		admin = utilisateurs.save(new Administrateur("Admin", "Nadia", "admin@iit.tn", "x"));
		encadrant = utilisateurs.save(new Enseignant("Zayani", "Mohamed", "encadrant@iit.tn", "x", "Spring"));
		autreEnseignant = utilisateurs.save(new Enseignant("Mansour", "Leila", "autre@iit.tn", "x", "Données"));
		ali = etudiant("Salah", "Ali", "MAT-1", encadrant);
		mia = etudiant("Ben Amor", "Mia", "MAT-2", autreEnseignant);
		omar = etudiant("Belhadj", "Omar", "MAT-3", null);
		entreprise = entreprises.save(new Entreprise("Telnet", "Informatique", "Sfax"));
		stageAli = stageEnCours("Sujet d'Ali", ali);
		stageMia = stageEnCours("Sujet de Mia", mia);
	}

	private Etudiant etudiant(String nom, String prenom, String matricule, Enseignant encadrant) {
		Etudiant etudiant = new Etudiant(nom, prenom, matricule + "@iit.tn", "x", matricule, "Informatique",
				"3e année");
		etudiant.setEncadrant(encadrant);
		return utilisateurs.save(etudiant);
	}

	private Stage stageEnCours(String sujet, Etudiant etudiant) {
		Stage stage = new Stage(sujet, LocalDate.of(2027, 2, 1), LocalDate.of(2027, 5, 31), etudiant, entreprise);
		stage.setStatut(StatutStage.EN_COURS);
		return stages.save(stage);
	}

	protected static RequestPostProcessor en(Utilisateur utilisateur) {
		return user(new UtilisateurConnecte(utilisateur));
	}

	/** Envoi d'un formulaire avec son jeton CSRF, comme le fait le navigateur. */
	protected static MockHttpServletRequestBuilder envoyer(String url, Object... variables) {
		return post(url, variables).with(csrf());
	}

}
