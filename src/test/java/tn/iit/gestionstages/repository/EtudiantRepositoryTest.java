package tn.iit.gestionstages.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.dao.DataIntegrityViolationException;

import tn.iit.gestionstages.entity.Enseignant;
import tn.iit.gestionstages.entity.Etudiant;

@DataJpaTest
class EtudiantRepositoryTest {

	@Autowired
	private TestEntityManager em;

	@Autowired
	private EtudiantRepository etudiants;

	@Test
	void affecteUnEncadrantAUnEtudiant() {
		Enseignant encadrant = JeuDeDonnees.enseignant(em, "zayani");
		Etudiant etudiant = JeuDeDonnees.etudiant(em, "salah", null);
		em.flush();
		assertThat(etudiants.countByEncadrantIsNull()).isEqualTo(1);

		etudiant.setEncadrant(encadrant);
		em.flush();
		em.clear();

		assertThat(em.find(Etudiant.class, etudiant.getId()).getEncadrant().getId()).isEqualTo(encadrant.getId());
		assertThat(etudiants.countByEncadrantIsNull()).isZero();
		assertThat(etudiants.existsByEncadrantId(encadrant.getId())).isTrue();
	}

	@Test
	void neRetourneQueLesEtudiantsDeLEncadrantDemande() {
		Enseignant zayani = JeuDeDonnees.enseignant(em, "zayani");
		Enseignant autre = JeuDeDonnees.enseignant(em, "autre");
		JeuDeDonnees.etudiant(em, "salah", zayani);
		JeuDeDonnees.etudiant(em, "ali", zayani);
		JeuDeDonnees.etudiant(em, "mariem", autre);
		JeuDeDonnees.etudiant(em, "sansencadrant", null);
		em.flush();
		em.clear();

		assertThat(etudiants.findByEncadrantIdOrderByNomAscPrenomAsc(zayani.getId())).extracting(Etudiant::getNom)
			.containsExactly("ali", "salah");
	}

	@Test
	void listeLesEtudiantsSansStage() {
		Etudiant avecStage = JeuDeDonnees.etudiant(em, "avecstage", null);
		JeuDeDonnees.etudiant(em, "sansstage", null);
		JeuDeDonnees.stage(em, avecStage, JeuDeDonnees.entreprise(em, "Telnet"));
		em.flush();
		em.clear();

		assertThat(etudiants.findSansStage()).extracting(Etudiant::getNom).containsExactly("sansstage");
	}

	@Test
	void refuseDeuxEtudiantsAvecLeMemeMatricule() {
		etudiants.saveAndFlush(JeuDeDonnees.nouvelEtudiant("a@iit.tn", "MAT-1", "A"));

		Etudiant doublon = JeuDeDonnees.nouvelEtudiant("b@iit.tn", "MAT-1", "B");

		assertThat(etudiants.existsByMatriculeIgnoreCase("mat-1")).isTrue();
		assertThatThrownBy(() -> etudiants.saveAndFlush(doublon)).isInstanceOf(DataIntegrityViolationException.class);
	}

}
