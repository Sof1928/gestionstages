package tn.iit.gestionstages.config;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import tn.iit.gestionstages.dto.AvancementRequete;
import tn.iit.gestionstages.dto.EnseignantFormulaire;
import tn.iit.gestionstages.dto.EntrepriseFormulaire;
import tn.iit.gestionstages.dto.EtapeDto;
import tn.iit.gestionstages.dto.EtudiantFormulaire;
import tn.iit.gestionstages.dto.LivrableRequete;
import tn.iit.gestionstages.dto.ObservationFormulaire;
import tn.iit.gestionstages.dto.ReunionFormulaire;
import tn.iit.gestionstages.dto.StageFormulaire;
import tn.iit.gestionstages.entity.StatutReunion;
import tn.iit.gestionstages.entity.StatutStage;
import tn.iit.gestionstages.entity.TypeObservation;
import tn.iit.gestionstages.repository.UtilisateurRepository;
import tn.iit.gestionstages.service.AdministrateurService;
import tn.iit.gestionstages.service.EnseignantService;
import tn.iit.gestionstages.service.EntrepriseService;
import tn.iit.gestionstages.service.EtapeService;
import tn.iit.gestionstages.service.EtudiantService;
import tn.iit.gestionstages.service.LivrableService;
import tn.iit.gestionstages.service.ObservationService;
import tn.iit.gestionstages.service.ReunionService;
import tn.iit.gestionstages.service.StageService;

/**
 * Comptes et données fictifs, créés par les services pour respecter les règles de gestion. Le mot de passe est public :
 * le profil « dev » ne doit jamais être activé en production.
 */
@Component
@Profile("dev")
@Order(2)
class DonneesDemonstration implements ApplicationRunner {

	static final String MOT_DE_PASSE = "demo1234";

	static final String ADMIN = "admin@demo.test";

	private final UtilisateurRepository utilisateurs;

	private final AdministrateurService administrateurs;

	private final EnseignantService enseignants;

	private final EtudiantService etudiants;

	private final EntrepriseService entreprises;

	private final StageService stages;

	private final EtapeService etapes;

	private final ReunionService reunions;

	private final ObservationService observations;

	private final LivrableService livrables;

	DonneesDemonstration(UtilisateurRepository utilisateurs, AdministrateurService administrateurs,
			EnseignantService enseignants, EtudiantService etudiants, EntrepriseService entreprises,
			StageService stages, EtapeService etapes, ReunionService reunions, ObservationService observations,
			LivrableService livrables) {
		this.utilisateurs = utilisateurs;
		this.administrateurs = administrateurs;
		this.enseignants = enseignants;
		this.etudiants = etudiants;
		this.entreprises = entreprises;
		this.stages = stages;
		this.etapes = etapes;
		this.reunions = reunions;
		this.observations = observations;
		this.livrables = livrables;
	}

	@Override
	@Transactional
	public void run(ApplicationArguments arguments) {
		if (utilisateurs.existsByEmail(ADMIN)) {
			return;
		}
		administrateurs.creer("Karray", "Nadia", ADMIN, MOT_DE_PASSE);
		Long sami = enseignant("Trabelsi", "Sami", "Génie logiciel");
		Long leila = enseignant("Mansour", "Leila", "Science des données");
		Long medina = entreprise("Medina Logiciels", "Édition de logiciels", "Sfax");
		Long carthage = entreprise("Carthage Données", "Analyse de données", "Tunis");

		// Stage avancé : deux étapes validées, la troisième en cours
		Long amine = etudiant("Jaziri", "Amine", "DEMO-001", sami);
		Long stageAmine = stage("Application de gestion des congés", amine, medina, StatutStage.EN_COURS);
		List<EtapeDto> etapesAmine = stages.consulterPourEtudiant(amine).etapes();
		declarerEtValider(amine, sami, etapesAmine.subList(0, 2));
		etapes.declarerAvancement(amine, etapesAmine.get(2).id(),
				new AvancementRequete(60, "Module de demande de congé terminé, validation par le responsable en cours."));
		reunions.creer(sami, stageAmine, new ReunionFormulaire(LocalDateTime.now().minusDays(10).withHour(10).withMinute(0),
				"Salle B12", "Revue de la conception", "Modèle de données validé.", StatutReunion.TENUE));
		reunions.creer(sami, stageAmine, new ReunionFormulaire(LocalDateTime.now().plusDays(5).withHour(14).withMinute(30),
				"https://visio.example.org/suivi-amine", "Démonstration du premier module", null,
				StatutReunion.PLANIFIEE));
		observations.ajouter(sami, stageAmine, new ObservationFormulaire(TypeObservation.OBSERVATION,
				"Bonne compréhension du besoin et travail régulier."));
		observations.ajouter(sami, stageAmine, new ObservationFormulaire(TypeObservation.RECOMMANDATION,
				"Ajouter des tests avant de commencer le module suivant."));
		livrables.deposer(amine, new LivrableRequete("Dossier de conception", "Diagrammes et maquettes",
				"https://example.org/livrables/conception"));

		// Étape déclarée à 100 % : l'encadrante peut la valider pendant la démonstration
		Long yasmine = etudiant("Gharbi", "Yasmine", "DEMO-002", leila);
		stage("Tableau de bord des ventes", yasmine, carthage, StatutStage.EN_COURS);
		etapes.declarerAvancement(yasmine, stages.consulterPourEtudiant(yasmine).etapes().getFirst().id(),
				new AvancementRequete(100, "Périmètre et planning validés avec l'entreprise."));

		// Stage terminé, stage planifié et étudiante encore sans stage
		Long rami = etudiant("Ferchichi", "Rami", "DEMO-003", sami);
		Long stageRami = stage("Migration d'un site vitrine", rami, medina, StatutStage.EN_COURS);
		declarerEtValider(rami, sami, stages.consulterPourEtudiant(rami).etapes());
		stages.changerStatut(stageRami, StatutStage.TERMINE);
		stage("Prévision de la demande", etudiant("Belhadj", "Omar", "DEMO-004", leila), carthage,
				StatutStage.PLANIFIE);
		etudiant("Chaabane", "Ines", "DEMO-005", null);
	}

	private static String email(String nom, String prenom) {
		return prenom + "." + nom + "@demo.test";
	}

	private Long enseignant(String nom, String prenom, String specialite) {
		return enseignants.creer(new EnseignantFormulaire(nom, prenom, email(nom, prenom), MOT_DE_PASSE, specialite))
			.id();
	}

	private Long etudiant(String nom, String prenom, String matricule, Long encadrantId) {
		Long id = etudiants
			.creer(new EtudiantFormulaire(nom, prenom, email(nom, prenom), MOT_DE_PASSE, matricule,
					"Génie informatique", "3e année"))
			.id();
		if (encadrantId != null) {
			etudiants.affecterEncadrant(id, encadrantId);
		}
		return id;
	}

	private Long entreprise(String nom, String secteur, String ville) {
		return entreprises.creer(new EntrepriseFormulaire(nom, secteur, null, ville, null, null)).id();
	}

	private Long stage(String sujet, Long etudiantId, Long entrepriseId, StatutStage statut) {
		LocalDate debut = LocalDate.now().minusMonths(1);
		Long id = stages
			.creer(new StageFormulaire(sujet, null, debut, debut.plusMonths(4), etudiantId, entrepriseId, null, null))
			.id();
		if (statut == StatutStage.EN_COURS) {
			stages.changerStatut(id, statut);
		}
		return id;
	}

	private void declarerEtValider(Long etudiantId, Long encadrantId, List<EtapeDto> aValider) {
		for (EtapeDto etape : aValider) {
			etapes.declarerAvancement(etudiantId, etape.id(), new AvancementRequete(100, "Étape terminée."));
			etapes.valider(encadrantId, etape.id());
		}
	}

}
