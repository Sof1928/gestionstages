package tn.iit.gestionstages.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import tn.iit.gestionstages.entity.Stage;
import tn.iit.gestionstages.entity.StatutStage;

/** Les méthodes « AvecDetails » chargent en une seule requête tout ce qu'une page affiche. */
public interface StageRepository extends JpaRepository<Stage, Long> {

	@EntityGraph(attributePaths = { "etudiant.encadrant", "entreprise", "etapes" })
	List<Stage> findAvecDetailsByOrderByDateDebutDesc();

	@EntityGraph(attributePaths = { "etudiant.encadrant", "entreprise", "etapes" })
	Optional<Stage> findAvecDetailsById(Long id);

	@EntityGraph(attributePaths = { "etudiant.encadrant", "entreprise", "etapes" })
	Optional<Stage> findAvecDetailsByEtudiantId(Long etudiantId);

	@EntityGraph(attributePaths = { "etudiant.encadrant", "entreprise", "etapes" })
	List<Stage> findAvecDetailsByEtudiantEncadrantIdOrderByDateDebutDesc(Long encadrantId);

	boolean existsByEtudiantId(Long etudiantId);

	boolean existsByEntrepriseId(Long entrepriseId);

	long countByStatut(StatutStage statut);

	@Query("""
			select s.entreprise.nom as libelle, count(s) as nombre
			from Stage s
			group by s.entreprise.nom
			order by count(s) desc, s.entreprise.nom
			""")
	List<NombreParLibelle> compterParEntreprise();

}
