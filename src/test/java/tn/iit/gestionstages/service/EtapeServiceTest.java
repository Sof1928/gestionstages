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
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.AdditionalAnswers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import tn.iit.gestionstages.dto.AvancementRequete;
import tn.iit.gestionstages.dto.DeclarationAvancementDto;
import tn.iit.gestionstages.dto.EtapeDto;
import tn.iit.gestionstages.entity.Etape;
import tn.iit.gestionstages.entity.Stage;
import tn.iit.gestionstages.entity.StatutEtape;
import tn.iit.gestionstages.entity.StatutStage;
import tn.iit.gestionstages.exception.AccesRefuseException;
import tn.iit.gestionstages.exception.RegleMetierException;
import tn.iit.gestionstages.repository.DeclarationAvancementRepository;
import tn.iit.gestionstages.repository.EtapeRepository;
import tn.iit.gestionstages.repository.StageRepository;

@ExtendWith(MockitoExtension.class)
class EtapeServiceTest {

	private static final AvancementRequete TERMINEE = new AvancementRequete(100, "Étape terminée");

	@Mock
	private EtapeRepository etapes;

	@Mock
	private DeclarationAvancementRepository declarations;

	@Mock
	private StageRepository stages;

	private EtapeService service;

	@BeforeEach
	void preparer() {
		service = new EtapeService(etapes, declarations, new AccesStage(stages));
	}

	/** Place l'étape demandée (0 = première) d'un stage dans le repository simulé. */
	private Etape enBase(StatutStage statut, int position) {
		Stage stage = Exemples.stage(statut);
		Etape etape = stage.getEtapes().get(position);
		given(etapes.findAvecStageById(etape.getId())).willReturn(Optional.of(etape));
		return etape;
	}

	@Test
	void enregistreLaDeclarationEtMetLEtapeAJour() {
		Etape etape = enBase(StatutStage.EN_COURS, 0);
		given(declarations.save(any())).will(AdditionalAnswers.returnsFirstArg());

		DeclarationAvancementDto declaration = service.declarerAvancement(Exemples.ETUDIANT, etape.getId(),
				new AvancementRequete(60, "Entretiens réalisés"));

		assertThat(declaration.pourcentage()).isEqualTo(60);
		assertThat(declaration.dateDeclaration()).isNotNull();
		assertThat(etape.getAvancement()).isEqualTo(60);
		assertThat(etape.getStatut()).isEqualTo(StatutEtape.EN_COURS);
	}

	@Test
	void refuseLaDeclarationDUnAutreEtudiant() {
		Etape etape = enBase(StatutStage.EN_COURS, 0);

		assertThatExceptionOfType(AccesRefuseException.class)
			.isThrownBy(() -> service.declarerAvancement(Exemples.AUTRE_ETUDIANT, etape.getId(), TERMINEE));
		assertThat(etape.getAvancement()).isZero();
		then(declarations).should(never()).save(any());
	}

	@ParameterizedTest
	@EnumSource(value = StatutStage.class, names = { "PLANIFIE", "TERMINE" })
	void refuseDeclarationEtValidationHorsDUnStageEnCours(StatutStage statut) {
		Etape etape = enBase(statut, 0);
		etape.declarerAvancement(100);

		assertThatExceptionOfType(RegleMetierException.class)
			.isThrownBy(() -> service.declarerAvancement(Exemples.ETUDIANT, etape.getId(), TERMINEE));
		assertThatExceptionOfType(RegleMetierException.class)
			.isThrownBy(() -> service.valider(Exemples.ENCADRANT, etape.getId()));
	}

	@Test
	void valideUneEtapeDeclareeACentPourCent() {
		Etape etape = enBase(StatutStage.EN_COURS, 0);
		etape.declarerAvancement(100);

		EtapeDto validee = service.valider(Exemples.ENCADRANT, etape.getId());

		assertThat(validee.statut()).isEqualTo(StatutEtape.VALIDEE);
		assertThat(validee.dateValidation()).isNotNull();
		assertThat(validee.validable()).isFalse();
		assertThat(etape.getStage().getProgression()).isEqualTo(20);
	}

	@Test
	void refuseLaValidationParUnAutreEnseignant() {
		Etape etape = enBase(StatutStage.EN_COURS, 0);
		etape.declarerAvancement(100);

		assertThatExceptionOfType(AccesRefuseException.class)
			.isThrownBy(() -> service.valider(Exemples.AUTRE_ENSEIGNANT, etape.getId()));
		assertThat(etape.getStatut()).isEqualTo(StatutEtape.EN_COURS);
	}

	@Test
	void refuseDeValiderUneEtapeIncomplete() {
		Etape etape = enBase(StatutStage.EN_COURS, 0);
		etape.declarerAvancement(99);

		assertThatExceptionOfType(RegleMetierException.class)
			.isThrownBy(() -> service.valider(Exemples.ENCADRANT, etape.getId()))
			.withMessageContaining("100 %");
	}

	@Test
	void refuseDeValiderAvantLesEtapesPrecedentes() {
		Etape deuxieme = enBase(StatutStage.EN_COURS, 1);
		deuxieme.declarerAvancement(100);

		assertThatExceptionOfType(RegleMetierException.class)
			.isThrownBy(() -> service.valider(Exemples.ENCADRANT, deuxieme.getId()))
			.withMessageContaining("précédentes");
	}

	@Test
	void uneEtapeValideeNeChangePlus() {
		Etape etape = enBase(StatutStage.EN_COURS, 0);
		LocalDateTime date = LocalDateTime.of(2027, 3, 1, 9, 0);
		etape.declarerAvancement(100);
		etape.valider(date);

		assertThatExceptionOfType(RegleMetierException.class).isThrownBy(() -> service
			.declarerAvancement(Exemples.ETUDIANT, etape.getId(), new AvancementRequete(50, "Retour en arrière")));
		assertThatExceptionOfType(RegleMetierException.class)
			.isThrownBy(() -> service.valider(Exemples.ENCADRANT, etape.getId()))
			.withMessageContaining("déjà validée");
		assertThat(etape.getDateValidation()).isEqualTo(date);
		assertThat(etape.getAvancement()).isEqualTo(100);
	}

}
