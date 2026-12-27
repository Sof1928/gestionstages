package tn.iit.gestionstages.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;

import java.util.List;

import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.dao.DataIntegrityViolationException;

import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.PersistenceUnitUtil;
import tn.iit.gestionstages.entity.Enseignant;
import tn.iit.gestionstages.entity.Entreprise;
import tn.iit.gestionstages.entity.Etape;
import tn.iit.gestionstages.entity.Etudiant;
import tn.iit.gestionstages.entity.Stage;
import tn.iit.gestionstages.entity.StatutEtape;
import tn.iit.gestionstages.entity.StatutStage;
import tn.iit.gestionstages.entity.TypeEtape;

@DataJpaTest
class StageRepositoryTest {

	@Autowired
	private TestEntityManager em;

	@Autowired
	private EntityManagerFactory emf;

	@Autowired
	private StageRepository stages;

	@Autowired
	private EtapeRepository etapes;

	@Test
	void creeUnStagePlanifieAvecSesCinqEtapesDansLOrdre() {
		Stage stage = JeuDeDonnees.stage(em, JeuDeDonnees.etudiant(em, "salah", null),
				JeuDeDonnees.entreprise(em, "Telnet"));
		em.flush();
		em.clear();

		Stage relu = stages.findAvecDetailsById(stage.getId()).orElseThrow();

		assertThat(relu.getStatut()).isEqualTo(StatutStage.PLANIFIE);
		assertThat(relu.getEtapes()).extracting(Etape::getType)
			.containsExactly(TypeEtape.CADRAGE, TypeEtape.CONCEPTION, TypeEtape.REALISATION, TypeEtape.RAPPORT,
					TypeEtape.SOUTENANCE);
		assertThat(relu.getEtapes()).allSatisfy(etape -> {
			assertThat(etape.getStatut()).isEqualTo(StatutEtape.A_FAIRE);
			assertThat(etape.getAvancement()).isZero();
			assertThat(etape.getDateValidation()).isNull();
		});
	}

	@Test
	void refuseUnSecondStagePourLeMemeEtudiant() {
		Etudiant etudiant = JeuDeDonnees.etudiant(em, "salah", null);
		Entreprise entreprise = JeuDeDonnees.entreprise(em, "Telnet");
		JeuDeDonnees.stage(em, etudiant, entreprise);
		em.flush();

		Stage second = new Stage("Second", JeuDeDonnees.DEBUT, JeuDeDonnees.FIN, etudiant, entreprise);

		assertThat(stages.existsByEtudiantId(etudiant.getId())).isTrue();
		assertThatThrownBy(() -> stages.saveAndFlush(second)).isInstanceOf(DataIntegrityViolationException.class);
	}

	@Test
	void refuseUneDateDeFinQuiNeSuitPasLaDateDeDebut() {
		Etudiant etudiant = JeuDeDonnees.etudiant(em, "salah", null);
		Entreprise entreprise = JeuDeDonnees.entreprise(em, "Telnet");
		em.flush();

		Stage invalide = new Stage("Sujet", JeuDeDonnees.DEBUT, JeuDeDonnees.DEBUT, etudiant, entreprise);

		assertThatThrownBy(() -> stages.saveAndFlush(invalide)).isInstanceOf(DataIntegrityViolationException.class);
	}

	@Test
	void neChargeAucuneRelationSansQueCeSoitDemande() {
		Enseignant encadrant = JeuDeDonnees.enseignant(em, "zayani");
		Stage stage = JeuDeDonnees.stage(em, JeuDeDonnees.etudiant(em, "salah", encadrant),
				JeuDeDonnees.entreprise(em, "Telnet"));
		em.flush();
		em.clear();

		Stage relu = stages.findById(stage.getId()).orElseThrow();

		PersistenceUnitUtil chargement = emf.getPersistenceUnitUtil();
		assertThat(chargement.isLoaded(relu, "etudiant")).isFalse();
		assertThat(chargement.isLoaded(relu, "entreprise")).isFalse();
		assertThat(chargement.isLoaded(relu, "etapes")).isFalse();
	}

	@Test
	void chargeLaListeDetailleeEnUneSeuleRequete() {
		for (int i = 1; i <= 3; i++) {
			JeuDeDonnees.stage(em, JeuDeDonnees.etudiant(em, "etudiant" + i, JeuDeDonnees.enseignant(em, "ens" + i)),
					JeuDeDonnees.entreprise(em, "Entreprise " + i));
		}
		em.flush();
		em.clear();
		Statistics statistiques = emf.unwrap(SessionFactory.class).getStatistics();
		statistiques.clear();

		List<Stage> liste = stages.findAvecDetailsByOrderByDateDebutDesc();
		liste.forEach(stage -> {
			assertThat(stage.getEtudiant().getEncadrant().getNom()).startsWith("ens");
			assertThat(stage.getEntreprise().getNom()).startsWith("Entreprise");
			assertThat(stage.getEtapes()).hasSize(5);
		});

		assertThat(liste).hasSize(3);
		assertThat(statistiques.getPrepareStatementCount()).isEqualTo(1);
	}

	@Test
	void retrouveLesStagesDUnEncadrantEtCeluiDUnEtudiant() {
		Enseignant zayani = JeuDeDonnees.enseignant(em, "zayani");
		Entreprise telnet = JeuDeDonnees.entreprise(em, "Telnet");
		Etudiant salah = JeuDeDonnees.etudiant(em, "salah", zayani);
		Etudiant mariem = JeuDeDonnees.etudiant(em, "mariem", JeuDeDonnees.enseignant(em, "autre"));
		Stage stageDeSalah = JeuDeDonnees.stage(em, salah, telnet);
		JeuDeDonnees.stage(em, mariem, telnet);
		em.flush();
		em.clear();

		assertThat(stages.findAvecDetailsByEtudiantEncadrantIdOrderByDateDebutDesc(zayani.getId()))
			.extracting(Stage::getId)
			.containsExactly(stageDeSalah.getId());
		assertThat(stages.findAvecDetailsByEtudiantId(salah.getId())).get()
			.returns(stageDeSalah.getId(), Stage::getId);
	}

	@Test
	void compteLesStagesParStatutEtParEntreprise() {
		Entreprise telnet = JeuDeDonnees.entreprise(em, "Telnet");
		Entreprise vermeg = JeuDeDonnees.entreprise(em, "Vermeg");
		JeuDeDonnees.entreprise(em, "Sans stage");
		JeuDeDonnees.stage(em, JeuDeDonnees.etudiant(em, "a", null), vermeg);
		JeuDeDonnees.stage(em, JeuDeDonnees.etudiant(em, "b", null), telnet);
		JeuDeDonnees.stage(em, JeuDeDonnees.etudiant(em, "c", null), telnet).setStatut(StatutStage.EN_COURS);
		em.flush();

		assertThat(stages.countByStatut(StatutStage.PLANIFIE)).isEqualTo(2);
		assertThat(stages.countByStatut(StatutStage.EN_COURS)).isEqualTo(1);
		assertThat(stages.countByStatut(StatutStage.TERMINE)).isZero();
		assertThat(stages.compterParEntreprise()).extracting(NombreParLibelle::getLibelle, NombreParLibelle::getNombre)
			.containsExactly(tuple("Telnet", 2L), tuple("Vermeg", 1L));
		assertThat(stages.existsByEntrepriseId(telnet.getId())).isTrue();
	}

	@Test
	void supprimerUnStageSupprimeSesEtapesMaisPasLEtudiant() {
		Etudiant etudiant = JeuDeDonnees.etudiant(em, "salah", null);
		Stage stage = JeuDeDonnees.stage(em, etudiant, JeuDeDonnees.entreprise(em, "Telnet"));
		em.flush();
		assertThat(etapes.count()).isEqualTo(5);

		stages.delete(stage);
		em.flush();
		em.clear();

		assertThat(etapes.count()).isZero();
		assertThat(em.find(Etudiant.class, etudiant.getId())).isNotNull();
	}

}
