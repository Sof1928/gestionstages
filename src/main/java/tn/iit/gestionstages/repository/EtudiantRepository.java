package tn.iit.gestionstages.repository;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import tn.iit.gestionstages.entity.Etudiant;

public interface EtudiantRepository extends JpaRepository<Etudiant, Long> {

	@EntityGraph(attributePaths = "encadrant")
	List<Etudiant> findAllByOrderByNomAscPrenomAsc();

	@EntityGraph(attributePaths = "encadrant")
	List<Etudiant> findByEncadrantIdOrderByNomAscPrenomAsc(Long encadrantId);

	@Query("""
			select e from Etudiant e
			left join fetch e.encadrant
			where not exists (select s.id from Stage s where s.etudiant = e)
			order by e.nom, e.prenom
			""")
	List<Etudiant> findSansStage();

	boolean existsByMatriculeIgnoreCase(String matricule);

	boolean existsByEncadrantId(Long encadrantId);

	long countByEncadrantIsNull();

}
