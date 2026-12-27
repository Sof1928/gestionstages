package tn.iit.gestionstages.repository;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import tn.iit.gestionstages.entity.DeclarationAvancement;

public interface DeclarationAvancementRepository extends JpaRepository<DeclarationAvancement, Long> {

	@EntityGraph(attributePaths = "etape")
	List<DeclarationAvancement> findByEtapeStageIdOrderByDateDeclarationDesc(Long stageId);

}
