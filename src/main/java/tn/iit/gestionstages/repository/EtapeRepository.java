package tn.iit.gestionstages.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import tn.iit.gestionstages.entity.Etape;
import tn.iit.gestionstages.entity.StatutEtape;

public interface EtapeRepository extends JpaRepository<Etape, Long> {

	/** L'étudiant et son encadrant sont nécessaires au contrôle d'accès par propriétaire. */
	@EntityGraph(attributePaths = "stage.etudiant.encadrant")
	Optional<Etape> findAvecStageById(Long id);

	long countByStatut(StatutEtape statut);

}
