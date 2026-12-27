package tn.iit.gestionstages.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

import jakarta.persistence.EntityManagerFactory;
import jakarta.validation.ConstraintViolationException;
import tn.iit.gestionstages.entity.DeclarationAvancement;
import tn.iit.gestionstages.entity.Enseignant;
import tn.iit.gestionstages.entity.Etape;
import tn.iit.gestionstages.entity.Livrable;
import tn.iit.gestionstages.entity.Observation;
import tn.iit.gestionstages.entity.Reunion;
import tn.iit.gestionstages.entity.Stage;
import tn.iit.gestionstages.entity.StatutEtape;
import tn.iit.gestionstages.entity.StatutReunion;
import tn.iit.gestionstages.entity.TypeObservation;

/** Étapes, déclarations, réunions, observations et livrables rattachés à un stage. */
@DataJpaTest
class SuiviRepositoryTest {

	private static final LocalDateTime LUNDI = LocalDateTime.of(2027, 2, 8, 10, 0);

	private static final LocalDateTime MARDI = LUNDI.plusDays(1);

	@Autowired
	private TestEntityManager em;

	@Autowired
	private EntityManagerFactory emf;

	@Autowired
	private EtapeRepository etapes;

	@Autowired
	private DeclarationAvancementRepository declarations;

	@Autowired
	private ReunionRepository reunions;

	@Autowired
	private ObservationRepository observations;

	@Autowired
	private LivrableRepository livrables;

	private Enseignant encadrant;

	private Stage stage;

	private Stage autreStage;

	@BeforeEach
	void creerDeuxStages() {
		encadrant = JeuDeDonnees.enseignant(em, "zayani");
		stage = JeuDeDonnees.stage(em, JeuDeDonnees.etudiant(em, "salah", encadrant),
				JeuDeDonnees.entreprise(em, "Telnet"));
		autreStage = JeuDeDonnees.stage(em, JeuDeDonnees.etudiant(em, "mariem", null),
				JeuDeDonnees.entreprise(em, "Vermeg"));
		em.flush();
	}

	@Test
	void enregistreLAvancementPuisLaValidationDUneEtape() {
		Etape etape = stage.getEtapes().getFirst();
		etape.declarerAvancement(60);
		em.flush();
		em.clear();
		assertThat(etapes.findById(etape.getId())).get()
			.returns(60, Etape::getAvancement)
			.returns(StatutEtape.EN_COURS, Etape::getStatut);

		etapes.findById(etape.getId()).orElseThrow().valider(MARDI);
		em.flush();
		em.clear();

		assertThat(etapes.findById(etape.getId())).get()
			.returns(StatutEtape.VALIDEE, Etape::getStatut)
			.returns(MARDI, Etape::getDateValidation);
	}

	@Test
	void chargeLeProprietaireAvecLEtape() {
		Long etapeId = stage.getEtapes().getFirst().getId();
		em.clear();

		Etape relue = etapes.findAvecStageById(etapeId).orElseThrow();
		em.clear();

		assertThat(relue.getStage().getEtudiant().getEncadrant().getNom()).isEqualTo("zayani");
	}

	@Test
	void conserveLHistoriqueDesDeclarationsDuStageLaPlusRecenteDAbord() {
		em.persist(new DeclarationAvancement(stage.getEtapes().get(0), 40, "Première version", LUNDI));
		em.persist(new DeclarationAvancement(stage.getEtapes().get(1), 10, "Diagrammes", MARDI));
		em.persist(new DeclarationAvancement(autreStage.getEtapes().get(0), 90, "Autre stage", MARDI));
		em.flush();
		em.clear();

		assertThat(declarations.findByEtapeStageIdOrderByDateDeclarationDesc(stage.getId()))
			.extracting(DeclarationAvancement::getDescription)
			.containsExactly("Diagrammes", "Première version");
	}

	@Test
	void refuseUnPourcentageHorsLimites() {
		DeclarationAvancement invalide = new DeclarationAvancement(stage.getEtapes().getFirst(), 101, "Trop", LUNDI);

		assertThatThrownBy(() -> declarations.saveAndFlush(invalide)).isInstanceOf(ConstraintViolationException.class);
	}

	@Test
	void enregistreUneReunionEtSonCompteRendu() {
		Reunion reunion = em.persist(new Reunion(stage, LUNDI, "Salle B12", "Point d'avancement"));
		em.persist(new Reunion(stage, MARDI, "https://meet.example.org/suivi", "Revue"));
		em.persist(new Reunion(autreStage, MARDI, "Salle A1", "Autre stage"));
		assertThat(reunion.getStatut()).isEqualTo(StatutReunion.PLANIFIEE);

		reunion.setStatut(StatutReunion.TENUE);
		reunion.setCompteRendu("Cadrage validé");
		em.flush();
		em.clear();

		assertThat(reunions.findByStageIdOrderByDateHeureDesc(stage.getId())).extracting(Reunion::getOrdreDuJour)
			.containsExactly("Revue", "Point d'avancement");
		assertThat(reunions.findAvecStageById(reunion.getId())).get()
			.returns(StatutReunion.TENUE, Reunion::getStatut)
			.returns("Cadrage validé", Reunion::getCompteRendu);
	}

	@Test
	void chargeLAuteurAvecLesObservationsDuStage() {
		em.persist(new Observation(stage, encadrant, TypeObservation.OBSERVATION, "Bon départ", LUNDI));
		em.persist(new Observation(stage, encadrant, TypeObservation.RECOMMANDATION, "Ajouter des tests", MARDI));
		em.flush();
		em.clear();

		var liste = observations.findByStageIdOrderByDateCreationDesc(stage.getId());

		assertThat(liste).extracting(Observation::getType)
			.containsExactly(TypeObservation.RECOMMANDATION, TypeObservation.OBSERVATION);
		assertThat(emf.getPersistenceUnitUtil().isLoaded(liste.getFirst(), "auteur")).isTrue();
		assertThat(observations.findByStageIdOrderByDateCreationDesc(autreStage.getId())).isEmpty();
		assertThat(observations.existsByAuteurId(encadrant.getId())).isTrue();
	}

	@Test
	void enregistreUnLivrableAvecUnLienOuUneDescription() {
		em.persist(new Livrable(stage, "Dépôt Git", null, "https://git.example.org/projet", LUNDI));
		em.persist(new Livrable(stage, "Rapport", "Remis en main propre", null, MARDI));
		em.flush();
		em.clear();

		assertThat(livrables.findByStageIdOrderByDateDepotDesc(stage.getId())).extracting(Livrable::getTitre)
			.containsExactly("Rapport", "Dépôt Git");
	}

}
