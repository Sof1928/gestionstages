package tn.iit.gestionstages.service;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.springframework.test.util.ReflectionTestUtils;

import tn.iit.gestionstages.entity.Enseignant;
import tn.iit.gestionstages.entity.Entreprise;
import tn.iit.gestionstages.entity.Etape;
import tn.iit.gestionstages.entity.Etudiant;
import tn.iit.gestionstages.entity.Stage;
import tn.iit.gestionstages.entity.StatutStage;

/** Entités en mémoire, avec un identifiant comme si elles venaient de la base. */
final class Exemples {

	static final Long ENCADRANT = 10L;

	static final Long AUTRE_ENSEIGNANT = 11L;

	static final Long ETUDIANT = 20L;

	static final Long AUTRE_ETUDIANT = 21L;

	static final Long STAGE = 40L;

	private Exemples() {
	}

	static Enseignant enseignant(Long id) {
		return avecId(new Enseignant("Zayani", "Mohamed", "enseignant" + id + "@iit.tn", "ancien-hachage", "Spring"),
				id);
	}

	static Etudiant etudiant(Long id, Enseignant encadrant) {
		Etudiant etudiant = avecId(new Etudiant("Salah", "Ali", "etudiant" + id + "@iit.tn", "ancien-hachage",
				"MAT-" + id, "Informatique", "3e année"), id);
		etudiant.setEncadrant(encadrant);
		return etudiant;
	}

	static Entreprise entreprise(Long id) {
		return avecId(new Entreprise("Telnet", "Informatique", "Sfax"), id);
	}

	/** Stage de ETUDIANT, encadré par ENCADRANT. */
	static Stage stage(StatutStage statut) {
		Stage stage = avecId(new Stage("Sujet", LocalDate.of(2027, 2, 1), LocalDate.of(2027, 5, 31),
				etudiant(ETUDIANT, enseignant(ENCADRANT)), entreprise(30L)), STAGE);
		stage.setStatut(statut);
		stage.getEtapes().forEach(etape -> avecId(etape, 100L + etape.getOrdre()));
		return stage;
	}

	static void validerToutesLesEtapes(Stage stage) {
		for (Etape etape : stage.getEtapes()) {
			etape.declarerAvancement(100);
			etape.valider(LocalDateTime.of(2027, 5, 1, 10, 0));
		}
	}

	static <T> T avecId(T entite, Long id) {
		ReflectionTestUtils.setField(entite, "id", id);
		return entite;
	}

}
