package tn.iit.gestionstages.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import tn.iit.gestionstages.dto.StatistiqueDto;
import tn.iit.gestionstages.dto.StatistiquesDto;
import tn.iit.gestionstages.entity.StatutEtape;
import tn.iit.gestionstages.entity.StatutStage;
import tn.iit.gestionstages.repository.EtapeRepository;
import tn.iit.gestionstages.repository.EtudiantRepository;
import tn.iit.gestionstages.repository.StageRepository;

@ExtendWith(MockitoExtension.class)
class StatistiquesServiceTest {

	@Mock
	private StageRepository stages;

	@Mock
	private EtudiantRepository etudiants;

	@Mock
	private EtapeRepository etapes;

	@InjectMocks
	private StatistiquesService service;

	@Test
	void calculeLesIndicateurs() {
		given(etudiants.count()).willReturn(5L);
		given(etudiants.countByEncadrantIsNull()).willReturn(1L);
		given(stages.count()).willReturn(3L);
		given(stages.countByStatut(StatutStage.PLANIFIE)).willReturn(1L);
		given(stages.countByStatut(StatutStage.EN_COURS)).willReturn(2L);
		given(etapes.count()).willReturn(15L);
		given(etapes.countByStatut(StatutEtape.VALIDEE)).willReturn(4L);

		StatistiquesDto resultat = service.calculer();

		assertThat(resultat.etudiantsSansStage()).isEqualTo(2);
		assertThat(resultat.etudiantsSansEncadrant()).isEqualTo(1);
		assertThat(resultat.progressionMoyenne()).isEqualTo(27);
		assertThat(resultat.stagesParStatut()).containsExactly(new StatistiqueDto("Planifié", 1),
				new StatistiqueDto("En cours", 2), new StatistiqueDto("Terminé", 0));
	}

	@Test
	void afficheZeroSansAucunStage() {
		assertThat(service.calculer().progressionMoyenne()).isZero();
	}

}
