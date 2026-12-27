package tn.iit.gestionstages.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.security.crypto.password.PasswordEncoder;

import tn.iit.gestionstages.dto.AvancementRequete;
import tn.iit.gestionstages.dto.DossierStageDto;
import tn.iit.gestionstages.dto.EnseignantFormulaire;
import tn.iit.gestionstages.dto.EntrepriseFormulaire;
import tn.iit.gestionstages.dto.EtapeDto;
import tn.iit.gestionstages.dto.EtudiantFormulaire;
import tn.iit.gestionstages.dto.LivrableRequete;
import tn.iit.gestionstages.dto.ObservationFormulaire;
import tn.iit.gestionstages.dto.ReunionFormulaire;
import tn.iit.gestionstages.dto.StageDto;
import tn.iit.gestionstages.dto.StageFormulaire;
import tn.iit.gestionstages.dto.StatistiquesDto;
import tn.iit.gestionstages.entity.StatutReunion;
import tn.iit.gestionstages.entity.StatutStage;
import tn.iit.gestionstages.entity.TypeObservation;
import tn.iit.gestionstages.exception.ChampInvalideException;
import tn.iit.gestionstages.repository.UtilisateurRepository;

/**
 * Déroule un stage complet avec les vrais services et une vraie base. Le test n'est pas @Transactional : chaque appel
 * utilise la transaction du service, comme en production, ce qui révèle un chargement LAZY oublié. WebEnvironment.NONE
 * lui donne un contexte, donc une base, que les autres tests ne partagent pas.
 */
@SpringBootTest(webEnvironment = WebEnvironment.NONE)
class ParcoursStageIntegrationTest {

	@Autowired
	private EtudiantService etudiants;

	@Autowired
	private EnseignantService enseignants;

	@Autowired
	private EntrepriseService entreprises;

	@Autowired
	private StageService stages;

	@Autowired
	private EtapeService etapes;

	@Autowired
	private ReunionService reunions;

	@Autowired
	private ObservationService observations;

	@Autowired
	private LivrableService livrables;

	@Autowired
	private DossierService dossiers;

	@Autowired
	private StatistiquesService statistiques;

	@Autowired
	private UtilisateurRepository utilisateurs;

	@Autowired
	private PasswordEncoder encodeur;

	@Test
	void derouleUnStageDeSaCreationASaFin() {
		// Administrateur : comptes, entreprise, stage et affectation
		Long encadrantId = enseignants
			.creer(new EnseignantFormulaire("Zayani", "Mohamed", "encadrant@iit.tn", "motdepasse", "Spring"))
			.id();
		EtudiantFormulaire fiche = new EtudiantFormulaire("Salah", "Ali", "ali@iit.tn", "motdepasse", "MAT-1",
				"Informatique", "3e année");
		Long etudiantId = etudiants.creer(fiche).id();
		Long entrepriseId = entreprises
			.creer(new EntrepriseFormulaire("Telnet", "Informatique", null, "Sfax", null, null))
			.id();
		assertThat(etudiants.listerSansStage()).hasSize(1);
		Long stageId = stages
			.creer(new StageFormulaire("Application web", null, LocalDate.of(2027, 2, 1), LocalDate.of(2027, 5, 31),
					etudiantId, entrepriseId, null, null))
			.id();
		etudiants.affecterEncadrant(etudiantId, encadrantId);
		stages.changerStatut(stageId, StatutStage.EN_COURS);

		assertThat(utilisateurs.findByEmail("ali@iit.tn")).get()
			.matches(compte -> encodeur.matches("motdepasse", compte.getMotDePasse()));
		assertThat(etudiants.modifier(etudiantId, fiche).nomEncadrant()).isEqualTo("Mohamed Zayani");
		assertThatExceptionOfType(ChampInvalideException.class).isThrownBy(() -> etudiants.creer(fiche));

		// Étudiant et encadrant : déclaration puis validation de chaque étape, dans l'ordre
		StageDto stage = stages.consulterPourEtudiant(etudiantId);
		for (EtapeDto etape : stage.etapes()) {
			etapes.declarerAvancement(etudiantId, etape.id(), new AvancementRequete(100, "Terminé"));
			assertThat(etapes.valider(encadrantId, etape.id()).dateValidation()).isNotNull();
		}
		reunions.creer(encadrantId, stageId, new ReunionFormulaire(LocalDateTime.of(2027, 3, 1, 10, 0), "Salle B12",
				"Point d'avancement", null, StatutReunion.PLANIFIEE));
		observations.ajouter(encadrantId, stageId,
				new ObservationFormulaire(TypeObservation.OBSERVATION, "Bon travail"));
		livrables.deposer(etudiantId, new LivrableRequete("Rapport", null, "https://example.org/rapport"));

		// Fin du stage et consultation par chaque rôle
		stages.changerStatut(stageId, StatutStage.TERMINE);

		DossierStageDto dossier = dossiers.consulterPourEncadrant(encadrantId, stageId);
		assertThat(dossier.stage().progression()).isEqualTo(100);
		assertThat(dossier.declarations()).hasSize(5);
		assertThat(dossier.reunions()).hasSize(1);
		assertThat(dossier.observations()).hasSize(1);
		assertThat(dossier.livrables()).hasSize(1);
		assertThat(observations.listerPourEtudiant(etudiantId)).singleElement()
			.returns("Mohamed Zayani", observation -> observation.auteur());
		assertThat(etapes.listerDeclarationsPourEtudiant(etudiantId)).hasSize(5);
		assertThat(reunions.listerPourEtudiant(etudiantId)).hasSize(1);
		assertThat(livrables.listerPourEtudiant(etudiantId)).hasSize(1);
		assertThat(stages.listerEtudiantsEncadres(encadrantId)).singleElement()
			.returns(StatutStage.TERMINE, encadre -> encadre.stage().statut());
		assertThat(stages.lister()).hasSize(1);

		StatistiquesDto indicateurs = statistiques.calculer();
		assertThat(indicateurs.nombreStages()).isEqualTo(1);
		assertThat(indicateurs.etudiantsSansStage()).isZero();
		assertThat(indicateurs.progressionMoyenne()).isEqualTo(100);
	}

}
