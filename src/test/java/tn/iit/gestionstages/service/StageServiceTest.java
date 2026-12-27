package tn.iit.gestionstages.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.AdditionalAnswers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import tn.iit.gestionstages.dto.EtudiantEncadreDto;
import tn.iit.gestionstages.dto.StageDto;
import tn.iit.gestionstages.dto.StageFormulaire;
import tn.iit.gestionstages.entity.Etudiant;
import tn.iit.gestionstages.entity.Stage;
import tn.iit.gestionstages.entity.StatutStage;
import tn.iit.gestionstages.exception.ChampInvalideException;
import tn.iit.gestionstages.exception.RegleMetierException;
import tn.iit.gestionstages.exception.RessourceIntrouvableException;
import tn.iit.gestionstages.repository.EntrepriseRepository;
import tn.iit.gestionstages.repository.EtudiantRepository;
import tn.iit.gestionstages.repository.StageRepository;

@ExtendWith(MockitoExtension.class)
class StageServiceTest {

	private static final StageFormulaire FORMULAIRE = new StageFormulaire("Application web", "Description",
			LocalDate.of(2027, 2, 1), LocalDate.of(2027, 5, 31), Exemples.ETUDIANT, 30L, "Tuteur", "tuteur@example.org");

	@Mock
	private StageRepository stages;

	@Mock
	private EtudiantRepository etudiants;

	@Mock
	private EntrepriseRepository entreprises;

	private StageService service;

	@BeforeEach
	void preparer() {
		service = new StageService(stages, etudiants, entreprises, new AccesStage(stages));
	}

	private Stage enBase(StatutStage statut) {
		Stage stage = Exemples.stage(statut);
		given(stages.findAvecDetailsById(Exemples.STAGE)).willReturn(Optional.of(stage));
		return stage;
	}

	@Test
	void creeUnStagePlanifieAvecCinqEtapes() {
		given(etudiants.findById(Exemples.ETUDIANT))
			.willReturn(Optional.of(Exemples.etudiant(Exemples.ETUDIANT, null)));
		given(entreprises.findById(30L)).willReturn(Optional.of(Exemples.entreprise(30L)));
		given(stages.save(any())).will(AdditionalAnswers.returnsFirstArg());

		StageDto cree = service.creer(FORMULAIRE);

		assertThat(cree.statut()).isEqualTo(StatutStage.PLANIFIE);
		assertThat(cree.etapes()).hasSize(5).noneMatch(etape -> etape.validable());
		assertThat(cree.progression()).isZero();
		assertThat(cree.nomTuteur()).isEqualTo("Tuteur");
	}

	@Test
	void refuseUnSecondStagePourLeMemeEtudiant() {
		given(etudiants.findById(Exemples.ETUDIANT))
			.willReturn(Optional.of(Exemples.etudiant(Exemples.ETUDIANT, null)));
		given(stages.existsByEtudiantId(Exemples.ETUDIANT)).willReturn(true);

		assertThatExceptionOfType(ChampInvalideException.class).isThrownBy(() -> service.creer(FORMULAIRE))
			.returns("etudiantId", ChampInvalideException::getChamp);
		then(stages).should(never()).save(any());
	}

	@Test
	void demarreUnStagePlanifieAvecUnEncadrantActif() {
		enBase(StatutStage.PLANIFIE);

		assertThat(service.changerStatut(Exemples.STAGE, StatutStage.EN_COURS).statut())
			.isEqualTo(StatutStage.EN_COURS);
	}

	@Test
	void refuseDeDemarrerSansEncadrantActif() {
		Stage stage = enBase(StatutStage.PLANIFIE);
		stage.getEtudiant().getEncadrant().setActif(false);
		assertThatExceptionOfType(RegleMetierException.class)
			.isThrownBy(() -> service.changerStatut(Exemples.STAGE, StatutStage.EN_COURS));

		stage.getEtudiant().setEncadrant(null);
		assertThatExceptionOfType(RegleMetierException.class)
			.isThrownBy(() -> service.changerStatut(Exemples.STAGE, StatutStage.EN_COURS));
		assertThat(stage.getStatut()).isEqualTo(StatutStage.PLANIFIE);
	}

	@Test
	void neTermineUnStageQueSiToutesLesEtapesSontValidees() {
		Stage stage = enBase(StatutStage.EN_COURS);
		assertThatExceptionOfType(RegleMetierException.class)
			.isThrownBy(() -> service.changerStatut(Exemples.STAGE, StatutStage.TERMINE));

		Exemples.validerToutesLesEtapes(stage);

		assertThat(service.changerStatut(Exemples.STAGE, StatutStage.TERMINE))
			.returns(StatutStage.TERMINE, StageDto::statut)
			.returns(100, StageDto::progression);
	}

	@ParameterizedTest
	@EnumSource(StatutStage.class)
	void refuseTouteTransitionDepuisUnStageTermine(StatutStage cible) {
		Stage stage = enBase(StatutStage.TERMINE);
		Exemples.validerToutesLesEtapes(stage);

		assertThatExceptionOfType(RegleMetierException.class)
			.isThrownBy(() -> service.changerStatut(Exemples.STAGE, cible));
	}

	@Test
	void refuseDeTerminerUnStageQuiNAPasDemarre() {
		Exemples.validerToutesLesEtapes(enBase(StatutStage.PLANIFIE));

		assertThatExceptionOfType(RegleMetierException.class)
			.isThrownBy(() -> service.changerStatut(Exemples.STAGE, StatutStage.TERMINE));
	}

	@Test
	void supprimeUnStagePlanifie() {
		Stage stage = enBase(StatutStage.PLANIFIE);

		service.supprimer(Exemples.STAGE);

		then(stages).should().delete(stage);
	}

	@ParameterizedTest
	@EnumSource(value = StatutStage.class, names = { "EN_COURS", "TERMINE" })
	void refuseDeSupprimerUnStageDejaCommence(StatutStage statut) {
		enBase(statut);

		assertThatExceptionOfType(RegleMetierException.class).isThrownBy(() -> service.supprimer(Exemples.STAGE));
		then(stages).should(never()).delete(any());
	}

	@Test
	void listeAussiLesEtudiantsEncadresSansStage() {
		Etudiant sansStage = Exemples.etudiant(Exemples.AUTRE_ETUDIANT, Exemples.enseignant(Exemples.ENCADRANT));
		Stage stage = Exemples.stage(StatutStage.EN_COURS);
		given(stages.findAvecDetailsByEtudiantEncadrantIdOrderByDateDebutDesc(Exemples.ENCADRANT))
			.willReturn(List.of(stage));
		given(etudiants.findByEncadrantIdOrderByNomAscPrenomAsc(Exemples.ENCADRANT))
			.willReturn(List.of(stage.getEtudiant(), sansStage));

		List<EtudiantEncadreDto> encadres = service.listerEtudiantsEncadres(Exemples.ENCADRANT);

		assertThat(encadres).hasSize(2);
		assertThat(encadres.get(0).stage().id()).isEqualTo(Exemples.STAGE);
		assertThat(encadres.get(1).stage()).isNull();
	}

	@Test
	void signaleUnStageInconnuOuNonAttribue() {
		assertThatExceptionOfType(RessourceIntrouvableException.class).isThrownBy(() -> service.consulter(99L));
		assertThatExceptionOfType(RessourceIntrouvableException.class)
			.isThrownBy(() -> service.consulterPourEtudiant(Exemples.ETUDIANT));
	}

}
