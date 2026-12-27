package tn.iit.gestionstages.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import tn.iit.gestionstages.entity.Enseignant;
import tn.iit.gestionstages.exception.RegleMetierException;
import tn.iit.gestionstages.repository.EnseignantRepository;
import tn.iit.gestionstages.repository.EtudiantRepository;
import tn.iit.gestionstages.repository.ObservationRepository;

@ExtendWith(MockitoExtension.class)
class EnseignantServiceTest {

	@Mock
	private EnseignantRepository enseignants;

	@Mock
	private EtudiantRepository etudiants;

	@Mock
	private ObservationRepository observations;

	@Mock
	private GestionComptes comptes;

	@InjectMocks
	private EnseignantService service;

	private Enseignant enseignant;

	@BeforeEach
	void preparer() {
		enseignant = Exemples.enseignant(Exemples.ENCADRANT);
		given(enseignants.findById(Exemples.ENCADRANT)).willReturn(Optional.of(enseignant));
	}

	@Test
	void refuseDeSupprimerUnEncadrant() {
		given(etudiants.existsByEncadrantId(Exemples.ENCADRANT)).willReturn(true);

		assertThatExceptionOfType(RegleMetierException.class).isThrownBy(() -> service.supprimer(Exemples.ENCADRANT));
		then(enseignants).should(never()).delete(any());
	}

	@Test
	void refuseDeSupprimerLAuteurDUneObservation() {
		given(observations.existsByAuteurId(Exemples.ENCADRANT)).willReturn(true);

		assertThatExceptionOfType(RegleMetierException.class).isThrownBy(() -> service.supprimer(Exemples.ENCADRANT));
		then(enseignants).should(never()).delete(any());
	}

	@Test
	void supprimeUnEnseignantSansLien() {
		service.supprimer(Exemples.ENCADRANT);

		then(enseignants).should().delete(enseignant);
	}

	@Test
	void desactiveUnCompte() {
		service.changerActivation(Exemples.ENCADRANT, false);

		assertThat(service.consulter(Exemples.ENCADRANT).actif()).isFalse();
	}

}
