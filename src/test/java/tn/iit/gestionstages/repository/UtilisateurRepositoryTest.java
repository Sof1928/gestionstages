package tn.iit.gestionstages.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.dao.DataIntegrityViolationException;

import tn.iit.gestionstages.entity.Administrateur;
import tn.iit.gestionstages.entity.Enseignant;
import tn.iit.gestionstages.entity.Etudiant;
import tn.iit.gestionstages.entity.Role;

@DataJpaTest
class UtilisateurRepositoryTest {

	@Autowired
	private TestEntityManager em;

	@Autowired
	private UtilisateurRepository utilisateurs;

	@Autowired
	private EnseignantRepository enseignants;

	@Test
	void retrouveLaBonneSousClasseEtSonRoleParEmail() {
		em.persist(new Administrateur("Admin", "Prénom", "admin@iit.tn", "hachage-fictif"));
		JeuDeDonnees.enseignant(em, "zayani");
		JeuDeDonnees.etudiant(em, "salah", null);
		em.flush();
		em.clear();

		assertThat(utilisateurs.findByEmail("admin@iit.tn")).get()
			.isInstanceOf(Administrateur.class)
			.returns(Role.ADMIN, u -> u.getRole());
		assertThat(utilisateurs.findByEmail("zayani@iit.tn")).get()
			.isInstanceOf(Enseignant.class)
			.returns(Role.ENSEIGNANT, u -> u.getRole());
		assertThat(utilisateurs.findByEmail("salah@etudiant.iit.tn")).get()
			.isInstanceOf(Etudiant.class)
			.returns(Role.ETUDIANT, u -> u.getRole());
		assertThat(utilisateurs.findByEmail("inconnu@iit.tn")).isEmpty();
	}

	@Test
	void refuseDeuxComptesAvecLeMemeEmailMalgreLaCasseEtLeType() {
		JeuDeDonnees.enseignant(em, "zayani");
		em.flush();

		Etudiant doublon = JeuDeDonnees.nouvelEtudiant(" Zayani@IIT.tn ", "MAT-1", "Autre");

		assertThat(doublon.getEmail()).isEqualTo("zayani@iit.tn");
		assertThatThrownBy(() -> utilisateurs.saveAndFlush(doublon))
			.isInstanceOf(DataIntegrityViolationException.class);
	}

	@Test
	void neProposeQueLesEnseignantsActifsTriesParNom() {
		JeuDeDonnees.enseignant(em, "mansour");
		JeuDeDonnees.enseignant(em, "ayadi");
		JeuDeDonnees.enseignant(em, "inactif").setActif(false);
		em.flush();
		em.clear();

		assertThat(enseignants.findByActifTrueOrderByNomAscPrenomAsc()).extracting(Enseignant::getNom)
			.containsExactly("ayadi", "mansour");
		assertThat(enseignants.findAllByOrderByNomAscPrenomAsc()).hasSize(3);
	}

}
