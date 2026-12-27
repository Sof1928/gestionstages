package tn.iit.gestionstages.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import tn.iit.gestionstages.entity.Reunion;

public interface ReunionRepository extends JpaRepository<Reunion, Long> {

	List<Reunion> findByStageIdOrderByDateHeureDesc(Long stageId);

	@EntityGraph(attributePaths = "stage.etudiant.encadrant")
	Optional<Reunion> findAvecStageById(Long id);

}
