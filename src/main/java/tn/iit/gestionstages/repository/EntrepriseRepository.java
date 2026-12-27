package tn.iit.gestionstages.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import tn.iit.gestionstages.entity.Entreprise;

public interface EntrepriseRepository extends JpaRepository<Entreprise, Long> {

	List<Entreprise> findAllByOrderByNomAsc();

	boolean existsByNomIgnoreCase(String nom);

}
