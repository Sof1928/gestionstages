package tn.iit.gestionstages.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

import tn.iit.gestionstages.entity.Entreprise;

@DataJpaTest
class EntrepriseRepositoryTest {

	@Autowired
	private EntrepriseRepository entreprises;

	@Test
	void refuseDeuxEntreprisesAvecLeMemeNom() {
		entreprises.saveAndFlush(new Entreprise("Telnet", "Informatique", "Sfax"));

		assertThat(entreprises.existsByNomIgnoreCase("TELNET")).isTrue();
		assertThatThrownBy(() -> entreprises.saveAndFlush(new Entreprise("Telnet", "Télécoms", "Tunis")))
			.isInstanceOf(DataIntegrityViolationException.class);
	}

	@Test
	void trieLesEntreprisesParNom() {
		entreprises.save(new Entreprise("Vermeg", "Finance", "Tunis"));
		entreprises.save(new Entreprise("Sofrecom", "Télécoms", "Tunis"));

		assertThat(entreprises.findAllByOrderByNomAsc()).extracting(Entreprise::getNom)
			.containsExactly("Sofrecom", "Vermeg");
	}

}
