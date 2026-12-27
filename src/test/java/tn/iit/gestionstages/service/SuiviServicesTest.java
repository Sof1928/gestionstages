package tn.iit.gestionstages.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;

import java.time.LocalDateTime;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.AdditionalAnswers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import tn.iit.gestionstages.dto.LivrableRequete;
import tn.iit.gestionstages.dto.ObservationDto;
import tn.iit.gestionstages.dto.ObservationFormulaire;
import tn.iit.gestionstages.dto.ReunionDto;
import tn.iit.gestionstages.dto.ReunionFormulaire;
import tn.iit.gestionstages.entity.Livrable;
import tn.iit.gestionstages.entity.Reunion;
import tn.iit.gestionstages.entity.Stage;
import tn.iit.gestionstages.entity.StatutReunion;
import tn.iit.gestionstages.entity.StatutStage;
import tn.iit.gestionstages.entity.TypeObservation;
import tn.iit.gestionstages.exception.AccesRefuseException;
import tn.iit.gestionstages.exception.RegleMetierException;
import tn.iit.gestionstages.repository.DeclarationAvancementRepository;
import tn.iit.gestionstages.repository.LivrableRepository;
import tn.iit.gestionstages.repository.ObservationRepository;
import tn.iit.gestionstages.repository.ReunionRepository;
import tn.iit.gestionstages.repository.StageRepository;

/** Réunions, observations, livrables et dossier : mêmes contrôles de propriétaire et de statut. */
@ExtendWith(MockitoExtension.class)
class SuiviServicesTest {

	private static final LocalDateTime DATE = LocalDateTime.of(2027, 3, 1, 10, 0);

	private static final ReunionFormulaire REUNION = new ReunionFormulaire(DATE, "Salle B12", "Point", "Fait",
			StatutReunion.TENUE);

	private static final ObservationFormulaire RECOMMANDATION = new ObservationFormulaire(
			TypeObservation.RECOMMANDATION, "Ajouter des tests");

	private static final LivrableRequete LIVRABLE = new LivrableRequete("Rapport v2", null, "https://example.org/r");

	@Mock
	private StageRepository stages;

	@Mock
	private ReunionRepository reunions;

	@Mock
	private ObservationRepository observations;

	@Mock
	private LivrableRepository livrables;

	@Mock
	private DeclarationAvancementRepository declarations;

	private ReunionService reunionService;

	private ObservationService observationService;

	private LivrableService livrableService;

	private DossierService dossierService;

	@BeforeEach
	void preparer() {
		AccesStage acces = new AccesStage(stages);
		reunionService = new ReunionService(reunions, acces);
		observationService = new ObservationService(observations, acces);
		livrableService = new LivrableService(livrables, acces);
		dossierService = new DossierService(acces, declarations, reunions, observations, livrables);
	}

	private void stageEnBase(StatutStage statut) {
		given(stages.findAvecDetailsById(Exemples.STAGE)).willReturn(Optional.of(Exemples.stage(statut)));
	}

	private Reunion reunionEnBase(StatutStage statut) {
		Reunion reunion = Exemples.avecId(new Reunion(Exemples.stage(statut), DATE, "Salle A1", "Revue"), 50L);
		given(reunions.findAvecStageById(50L)).willReturn(Optional.of(reunion));
		return reunion;
	}

	private Livrable livrableEnBase(StatutStage statut) {
		Livrable livrable = Exemples.avecId(new Livrable(Exemples.stage(statut), "Rapport", "v1", null, DATE), 60L);
		given(livrables.findAvecStageById(60L)).willReturn(Optional.of(livrable));
		return livrable;
	}

	@Test
	void lEncadrantCreeModifieEtSupprimeUneReunion() {
		stageEnBase(StatutStage.EN_COURS);
		given(reunions.save(any())).will(AdditionalAnswers.returnsFirstArg());
		assertThat(reunionService.creer(Exemples.ENCADRANT, Exemples.STAGE, REUNION))
			.returns(Exemples.STAGE, ReunionDto::stageId)
			.returns(StatutReunion.TENUE, ReunionDto::statut)
			.returns("Fait", ReunionDto::compteRendu);

		Reunion reunion = reunionEnBase(StatutStage.EN_COURS);
		assertThat(reunionService.modifier(Exemples.ENCADRANT, 50L, REUNION).lieu()).isEqualTo("Salle B12");

		reunionService.supprimer(Exemples.ENCADRANT, 50L);
		then(reunions).should().delete(reunion);
	}

	@Test
	void unAutreEnseignantNAccedeNiAuxReunionsNiAuDossier() {
		stageEnBase(StatutStage.EN_COURS);
		reunionEnBase(StatutStage.EN_COURS);

		assertThatExceptionOfType(AccesRefuseException.class)
			.isThrownBy(() -> reunionService.creer(Exemples.AUTRE_ENSEIGNANT, Exemples.STAGE, REUNION));
		assertThatExceptionOfType(AccesRefuseException.class)
			.isThrownBy(() -> reunionService.consulterPourEncadrant(Exemples.AUTRE_ENSEIGNANT, 50L));
		assertThatExceptionOfType(AccesRefuseException.class)
			.isThrownBy(() -> reunionService.modifier(Exemples.AUTRE_ENSEIGNANT, 50L, REUNION));
		assertThatExceptionOfType(AccesRefuseException.class)
			.isThrownBy(() -> reunionService.supprimer(Exemples.AUTRE_ENSEIGNANT, 50L));
		assertThatExceptionOfType(AccesRefuseException.class)
			.isThrownBy(() -> observationService.ajouter(Exemples.AUTRE_ENSEIGNANT, Exemples.STAGE, RECOMMANDATION));
		assertThatExceptionOfType(AccesRefuseException.class)
			.isThrownBy(() -> dossierService.consulterPourEncadrant(Exemples.AUTRE_ENSEIGNANT, Exemples.STAGE));
		then(reunions).should(never()).save(any());
		then(reunions).should(never()).delete(any());
		then(observations).should(never()).save(any());
	}

	@Test
	void unStageSansEncadrantNEstAccessibleAAucunEnseignant() {
		Stage stage = Exemples.stage(StatutStage.PLANIFIE);
		stage.getEtudiant().setEncadrant(null);
		given(stages.findAvecDetailsById(Exemples.STAGE)).willReturn(Optional.of(stage));

		assertThatExceptionOfType(AccesRefuseException.class)
			.isThrownBy(() -> dossierService.consulterPourEncadrant(Exemples.ENCADRANT, Exemples.STAGE));
		assertThat(dossierService.consulter(Exemples.STAGE).stage().id()).isEqualTo(Exemples.STAGE);
	}

	@Test
	void uneObservationGardeSonAuteur() {
		stageEnBase(StatutStage.EN_COURS);
		given(observations.save(any())).will(AdditionalAnswers.returnsFirstArg());

		assertThat(observationService.ajouter(Exemples.ENCADRANT, Exemples.STAGE, RECOMMANDATION))
			.returns("Mohamed Zayani", ObservationDto::auteur)
			.returns("Recommandation", ObservationDto::libelleType);
	}

	@Test
	void leSuiviEstFigeUneFoisLeStageTermine() {
		stageEnBase(StatutStage.TERMINE);
		reunionEnBase(StatutStage.TERMINE);
		livrableEnBase(StatutStage.TERMINE);
		given(stages.findAvecDetailsByEtudiantId(Exemples.ETUDIANT))
			.willReturn(Optional.of(Exemples.stage(StatutStage.TERMINE)));

		assertThatExceptionOfType(RegleMetierException.class)
			.isThrownBy(() -> reunionService.creer(Exemples.ENCADRANT, Exemples.STAGE, REUNION));
		assertThatExceptionOfType(RegleMetierException.class)
			.isThrownBy(() -> reunionService.modifier(Exemples.ENCADRANT, 50L, REUNION));
		assertThatExceptionOfType(RegleMetierException.class)
			.isThrownBy(() -> reunionService.supprimer(Exemples.ENCADRANT, 50L));
		assertThatExceptionOfType(RegleMetierException.class)
			.isThrownBy(() -> observationService.ajouter(Exemples.ENCADRANT, Exemples.STAGE, RECOMMANDATION));
		assertThatExceptionOfType(RegleMetierException.class)
			.isThrownBy(() -> livrableService.deposer(Exemples.ETUDIANT, LIVRABLE));
		assertThatExceptionOfType(RegleMetierException.class)
			.isThrownBy(() -> livrableService.modifier(Exemples.ETUDIANT, 60L, LIVRABLE));
		assertThatExceptionOfType(RegleMetierException.class)
			.isThrownBy(() -> livrableService.supprimer(Exemples.ETUDIANT, 60L));
	}

	@Test
	void lEtudiantModifiePuisSupprimeSonLivrable() {
		Livrable livrable = livrableEnBase(StatutStage.EN_COURS);

		assertThat(livrableService.modifier(Exemples.ETUDIANT, 60L, LIVRABLE).url())
			.isEqualTo("https://example.org/r");
		livrableService.supprimer(Exemples.ETUDIANT, 60L);

		then(livrables).should().delete(livrable);
	}

	@Test
	void unAutreEtudiantNAccedePasAuLivrable() {
		Livrable livrable = livrableEnBase(StatutStage.EN_COURS);

		assertThatExceptionOfType(AccesRefuseException.class)
			.isThrownBy(() -> livrableService.modifier(Exemples.AUTRE_ETUDIANT, 60L, LIVRABLE));
		assertThatExceptionOfType(AccesRefuseException.class)
			.isThrownBy(() -> livrableService.supprimer(Exemples.AUTRE_ETUDIANT, 60L));
		assertThat(livrable.getTitre()).isEqualTo("Rapport");
		then(livrables).should(never()).delete(any());
	}

}
