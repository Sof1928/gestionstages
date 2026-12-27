package tn.iit.gestionstages.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.iit.gestionstages.dto.EnseignantDto;
import tn.iit.gestionstages.dto.EnseignantFormulaire;
import tn.iit.gestionstages.entity.Enseignant;
import tn.iit.gestionstages.exception.RegleMetierException;
import tn.iit.gestionstages.exception.RessourceIntrouvableException;
import tn.iit.gestionstages.mapper.EnseignantMapper;
import tn.iit.gestionstages.repository.EnseignantRepository;
import tn.iit.gestionstages.repository.EtudiantRepository;
import tn.iit.gestionstages.repository.ObservationRepository;

@Service
@Transactional(readOnly = true)
public class EnseignantService {

	private final EnseignantRepository enseignants;

	private final EtudiantRepository etudiants;

	private final ObservationRepository observations;

	private final GestionComptes comptes;

	EnseignantService(EnseignantRepository enseignants, EtudiantRepository etudiants,
			ObservationRepository observations, GestionComptes comptes) {
		this.enseignants = enseignants;
		this.etudiants = etudiants;
		this.observations = observations;
		this.comptes = comptes;
	}

	public List<EnseignantDto> lister() {
		return enseignants.findAllByOrderByNomAscPrenomAsc().stream().map(EnseignantMapper::versDto).toList();
	}

	public List<EnseignantDto> listerActifs() {
		return enseignants.findByActifTrueOrderByNomAscPrenomAsc().stream().map(EnseignantMapper::versDto).toList();
	}

	public EnseignantDto consulter(Long id) {
		return EnseignantMapper.versDto(charger(id));
	}

	@Transactional
	public EnseignantDto creer(EnseignantFormulaire formulaire) {
		comptes.verifierEmailDisponible(formulaire.email());
		Enseignant enseignant = new Enseignant(formulaire.nom(), formulaire.prenom(), formulaire.email(),
				comptes.hacher(formulaire.motDePasse()), formulaire.specialite());
		return EnseignantMapper.versDto(enseignants.save(enseignant));
	}

	@Transactional
	public EnseignantDto modifier(Long id, EnseignantFormulaire formulaire) {
		Enseignant enseignant = charger(id);
		comptes.modifier(enseignant, formulaire.nom(), formulaire.prenom(), formulaire.email(),
				formulaire.motDePasse());
		enseignant.setSpecialite(formulaire.specialite());
		return EnseignantMapper.versDto(enseignant);
	}

	@Transactional
	public void changerActivation(Long id, boolean actif) {
		charger(id).setActif(actif);
	}

	@Transactional
	public void supprimer(Long id) {
		Enseignant enseignant = charger(id);
		if (etudiants.existsByEncadrantId(id)) {
			throw new RegleMetierException("Cet enseignant encadre des étudiants : affectez-les d'abord à un autre.");
		}
		if (observations.existsByAuteurId(id)) {
			throw new RegleMetierException(
					"Cet enseignant a rédigé des observations : désactivez son compte au lieu de le supprimer.");
		}
		enseignants.delete(enseignant);
	}

	private Enseignant charger(Long id) {
		return enseignants.findById(id)
			.orElseThrow(() -> new RessourceIntrouvableException("Cet enseignant n'existe pas."));
	}

}
