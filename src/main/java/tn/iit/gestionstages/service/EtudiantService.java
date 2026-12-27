package tn.iit.gestionstages.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.iit.gestionstages.dto.EtudiantDto;
import tn.iit.gestionstages.dto.EtudiantFormulaire;
import tn.iit.gestionstages.entity.Enseignant;
import tn.iit.gestionstages.entity.Etudiant;
import tn.iit.gestionstages.exception.ChampInvalideException;
import tn.iit.gestionstages.exception.RegleMetierException;
import tn.iit.gestionstages.exception.RessourceIntrouvableException;
import tn.iit.gestionstages.mapper.EtudiantMapper;
import tn.iit.gestionstages.repository.EnseignantRepository;
import tn.iit.gestionstages.repository.EtudiantRepository;
import tn.iit.gestionstages.repository.StageRepository;

@Service
@Transactional(readOnly = true)
public class EtudiantService {

	private final EtudiantRepository etudiants;

	private final EnseignantRepository enseignants;

	private final StageRepository stages;

	private final GestionComptes comptes;

	EtudiantService(EtudiantRepository etudiants, EnseignantRepository enseignants, StageRepository stages,
			GestionComptes comptes) {
		this.etudiants = etudiants;
		this.enseignants = enseignants;
		this.stages = stages;
		this.comptes = comptes;
	}

	public List<EtudiantDto> lister() {
		return etudiants.findAllByOrderByNomAscPrenomAsc().stream().map(EtudiantMapper::versDto).toList();
	}

	public List<EtudiantDto> listerSansStage() {
		return etudiants.findSansStage().stream().map(EtudiantMapper::versDto).toList();
	}

	public EtudiantDto consulter(Long id) {
		return EtudiantMapper.versDto(charger(id));
	}

	@Transactional
	public EtudiantDto creer(EtudiantFormulaire formulaire) {
		comptes.verifierEmailDisponible(formulaire.email());
		verifierMatriculeDisponible(formulaire.matricule());
		Etudiant etudiant = new Etudiant(formulaire.nom(), formulaire.prenom(), formulaire.email(),
				comptes.hacher(formulaire.motDePasse()), formulaire.matricule(), formulaire.filiere(),
				formulaire.niveau());
		return EtudiantMapper.versDto(etudiants.save(etudiant));
	}

	@Transactional
	public EtudiantDto modifier(Long id, EtudiantFormulaire formulaire) {
		Etudiant etudiant = charger(id);
		if (!formulaire.matricule().equalsIgnoreCase(etudiant.getMatricule())) {
			verifierMatriculeDisponible(formulaire.matricule());
		}
		comptes.modifier(etudiant, formulaire.nom(), formulaire.prenom(), formulaire.email(), formulaire.motDePasse());
		etudiant.setMatricule(formulaire.matricule());
		etudiant.setFiliere(formulaire.filiere());
		etudiant.setNiveau(formulaire.niveau());
		return EtudiantMapper.versDto(etudiant);
	}

	/** Remplace l'encadrant éventuel : le nouvel encadrant reprend alors tout le dossier. */
	@Transactional
	public EtudiantDto affecterEncadrant(Long etudiantId, Long enseignantId) {
		Etudiant etudiant = charger(etudiantId);
		Enseignant enseignant = enseignants.findById(enseignantId)
			.orElseThrow(() -> new RessourceIntrouvableException("Cet enseignant n'existe pas."));
		if (!enseignant.isActif()) {
			throw new RegleMetierException("Le compte de cet enseignant est désactivé.");
		}
		etudiant.setEncadrant(enseignant);
		return EtudiantMapper.versDto(etudiant);
	}

	@Transactional
	public void changerActivation(Long id, boolean actif) {
		charger(id).setActif(actif);
	}

	@Transactional
	public void supprimer(Long id) {
		Etudiant etudiant = charger(id);
		if (stages.existsByEtudiantId(id)) {
			throw new RegleMetierException("Cet étudiant a un stage : désactivez son compte au lieu de le supprimer.");
		}
		etudiants.delete(etudiant);
	}

	private Etudiant charger(Long id) {
		return etudiants.findById(id)
			.orElseThrow(() -> new RessourceIntrouvableException("Cet étudiant n'existe pas."));
	}

	private void verifierMatriculeDisponible(String matricule) {
		if (etudiants.existsByMatriculeIgnoreCase(matricule)) {
			throw new ChampInvalideException("matricule", "Ce matricule est déjà utilisé.");
		}
	}

}
