package tn.iit.gestionstages.repository;

import java.time.LocalDate;

import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

import tn.iit.gestionstages.entity.Enseignant;
import tn.iit.gestionstages.entity.Entreprise;
import tn.iit.gestionstages.entity.Etudiant;
import tn.iit.gestionstages.entity.Stage;

/** Entités valides minimales, enregistrées en base, communes aux tests de persistance. */
final class JeuDeDonnees {

	static final LocalDate DEBUT = LocalDate.of(2027, 2, 1);

	static final LocalDate FIN = LocalDate.of(2027, 5, 31);

	private static final String MOT_DE_PASSE = "hachage-fictif";

	private JeuDeDonnees() {
	}

	static Enseignant enseignant(TestEntityManager em, String nom) {
		return em.persist(new Enseignant(nom, "Prénom", nom + "@iit.tn", MOT_DE_PASSE, "Génie logiciel"));
	}

	static Etudiant etudiant(TestEntityManager em, String nom, Enseignant encadrant) {
		Etudiant etudiant = nouvelEtudiant(nom + "@etudiant.iit.tn", "MAT-" + nom, nom);
		etudiant.setEncadrant(encadrant);
		return em.persist(etudiant);
	}

	static Etudiant nouvelEtudiant(String email, String matricule, String nom) {
		return new Etudiant(nom, "Prénom", email, MOT_DE_PASSE, matricule, "Informatique", "3e année");
	}

	static Entreprise entreprise(TestEntityManager em, String nom) {
		return em.persist(new Entreprise(nom, "Informatique", "Sfax"));
	}

	static Stage stage(TestEntityManager em, Etudiant etudiant, Entreprise entreprise) {
		return em.persist(new Stage("Sujet de " + etudiant.getNom(), DEBUT, FIN, etudiant, entreprise));
	}

}
