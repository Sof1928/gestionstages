package tn.iit.gestionstages.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import tn.iit.gestionstages.dto.EntrepriseDto;
import tn.iit.gestionstages.dto.EntrepriseFormulaire;
import tn.iit.gestionstages.exception.ChampInvalideException;
import tn.iit.gestionstages.exception.RegleMetierException;
import tn.iit.gestionstages.repository.EntrepriseRepository;
import tn.iit.gestionstages.repository.StageRepository;

@ExtendWith(MockitoExtension.class)
class EntrepriseServiceTest {

	@Mock
	private EntrepriseRepository entreprises;

	@Mock
	private StageRepository stages;

	@InjectMocks
	private EntrepriseService service;

	private static EntrepriseFormulaire formulaire(String nom) {
		return new EntrepriseFormulaire(nom, "Télécoms", "Route de Tunis", "Tunis", "contact@example.org", "74000000");
	}

	@Test
	void refuseUnNomDejaUtilise() {
		given(entreprises.existsByNomIgnoreCase("Telnet")).willReturn(true);

		assertThatExceptionOfType(ChampInvalideException.class).isThrownBy(() -> service.creer(formulaire("Telnet")))
			.returns("nom", ChampInvalideException::getChamp);
		then(entreprises).should(never()).save(any());
	}

	@Test
	void modifieLaCasseDuNomEtLesCoordonnees() {
		given(entreprises.findById(30L)).willReturn(Optional.of(Exemples.entreprise(30L)));

		EntrepriseDto modifiee = service.modifier(30L, formulaire("TELNET"));

		assertThat(modifiee).isEqualTo(new EntrepriseDto(30L, "TELNET", "Télécoms", "Route de Tunis", "Tunis",
				"contact@example.org", "74000000"));
	}

	@Test
	void refuseDeSupprimerUneEntrepriseQuiAccueilleUnStage() {
		given(entreprises.findById(30L)).willReturn(Optional.of(Exemples.entreprise(30L)));
		given(stages.existsByEntrepriseId(30L)).willReturn(true);

		assertThatExceptionOfType(RegleMetierException.class).isThrownBy(() -> service.supprimer(30L));
		then(entreprises).should(never()).delete(any());
	}

}
