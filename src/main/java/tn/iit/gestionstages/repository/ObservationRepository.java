package tn.iit.gestionstages.repository;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import tn.iit.gestionstages.entity.Observation;

public interface ObservationRepository extends JpaRepository<Observation, Long> {

	@EntityGraph(attributePaths = "auteur")
	List<Observation> findByStageIdOrderByDateCreationDesc(Long stageId);

	boolean existsByAuteurId(Long auteurId);

}
