package tn.iit.gestionstages.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.never;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.AdditionalAnswers;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import tn.iit.gestionstages.dto.EtudiantDto;
import tn.iit.gestionstages.dto.EtudiantFormulaire;
import tn.iit.gestionstages.entity.Enseignant;
import tn.iit.gestionstages.entity.Etudiant;
import tn.iit.gestionstages.exception.ChampInvalideException;
import tn.iit.gestionstages.exception.RegleMetierException;
import tn.iit.gestionstages.exception.RessourceIntrouvableException;
import tn.iit.gestionstages.repository.EnseignantRepository;
import tn.iit.gestionstages.repository.EtudiantRepository;
import tn.iit.gestionstages.repository.StageRepository;

@ExtendWith(MockitoExtension.class)
class EtudiantServiceTest {

	private static final EtudiantFormulaire FORMULAIRE = new EtudiantFormulaire("Ben Ali", "Sami", "sami@iit.tn",
			"motdepasse", "MAT-9", "Informatique", "3e année");

	@Mock
	private EtudiantRepository etudiants;

	@Mock
	private EnseignantRepository enseignants;

	@Mock
	private StageRepository stages;

	@Mock
	private GestionComptes comptes;

	@InjectMocks
	private EtudiantService service;

	@Test
	void creeUnEtudiantAvecUnMotDePasseHache() {
		given(comptes.hacher("motdepasse")).willReturn("hachage");
		given(etudiants.save(any())).will(AdditionalAnswers.returnsFirstArg());

		EtudiantDto cree = service.creer(FORMULAIRE);

		ArgumentCaptor<Etudiant> enregistre = ArgumentCaptor.forClass(Etudiant.class);
		then(etudiants).should().save(enregistre.capture());
		assertThat(enregistre.getValue().getMotDePasse()).isEqualTo("hachage");
		assertThat(cree.matricule()).isEqualTo("MAT-9");
		assertThat(cree.nomEncadrant()).isNull();
	}

	@Test
	void refuseUnMatriculeOuUnEmailDejaUtilise() {
		given(etudiants.existsByMatriculeIgnoreCase("MAT-9")).willReturn(true);
		assertThatExceptionOfType(ChampInvalideException.class).isThrownBy(() -> service.creer(FORMULAIRE))
			.returns("matricule", ChampInvalideException::getChamp);

		willThrow(new ChampInvalideException("email", "pris")).given(comptes).verifierEmailDisponible("sami@iit.tn");
		assertThatExceptionOfType(ChampInvalideException.class).isThrownBy(() -> service.creer(FORMULAIRE))
			.returns("email", ChampInvalideException::getChamp);
		then(etudiants).should(never()).save(any());
	}

	@Test
	void affecteUnEncadrantActif() {
		given(etudiants.findById(Exemples.ETUDIANT))
			.willReturn(Optional.of(Exemples.etudiant(Exemples.ETUDIANT, null)));
		given(enseignants.findById(Exemples.ENCADRANT))
			.willReturn(Optional.of(Exemples.enseignant(Exemples.ENCADRANT)));

		EtudiantDto affecte = service.affecterEncadrant(Exemples.ETUDIANT, Exemples.ENCADRANT);

		assertThat(affecte.encadrantId()).isEqualTo(Exemples.ENCADRANT);
		assertThat(affecte.nomEncadrant()).isEqualTo("Mohamed Zayani");
	}

	@Test
	void refuseDAffecterUnEnseignantDesactive() {
		Etudiant etudiant = Exemples.etudiant(Exemples.ETUDIANT, null);
		Enseignant inactif = Exemples.enseignant(Exemples.ENCADRANT);
		inactif.setActif(false);
		given(etudiants.findById(Exemples.ETUDIANT)).willReturn(Optional.of(etudiant));
		given(enseignants.findById(Exemples.ENCADRANT)).willReturn(Optional.of(inactif));

		assertThatExceptionOfType(RegleMetierException.class)
			.isThrownBy(() -> service.affecterEncadrant(Exemples.ETUDIANT, Exemples.ENCADRANT));
		assertThat(etudiant.getEncadrant()).isNull();
	}

	@Test
	void neSupprimeQuUnEtudiantSansStage() {
		Etudiant etudiant = Exemples.etudiant(Exemples.ETUDIANT, null);
		given(etudiants.findById(Exemples.ETUDIANT)).willReturn(Optional.of(etudiant));
		given(stages.existsByEtudiantId(Exemples.ETUDIANT)).willReturn(true, false);

		assertThatExceptionOfType(RegleMetierException.class).isThrownBy(() -> service.supprimer(Exemples.ETUDIANT));
		then(etudiants).should(never()).delete(any());

		service.supprimer(Exemples.ETUDIANT);
		then(etudiants).should().delete(etudiant);
	}

	@Test
	void signaleUnEtudiantInconnu() {
		assertThatExceptionOfType(RessourceIntrouvableException.class).isThrownBy(() -> service.consulter(99L));
	}

}
