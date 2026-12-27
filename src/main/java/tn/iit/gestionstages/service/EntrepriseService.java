package tn.iit.gestionstages.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.iit.gestionstages.dto.EntrepriseDto;
import tn.iit.gestionstages.dto.EntrepriseFormulaire;
import tn.iit.gestionstages.entity.Entreprise;
import tn.iit.gestionstages.exception.ChampInvalideException;
import tn.iit.gestionstages.exception.RegleMetierException;
import tn.iit.gestionstages.exception.RessourceIntrouvableException;
import tn.iit.gestionstages.mapper.EntrepriseMapper;
import tn.iit.gestionstages.repository.EntrepriseRepository;
import tn.iit.gestionstages.repository.StageRepository;

@Service
@Transactional(readOnly = true)
public class EntrepriseService {

	private final EntrepriseRepository entreprises;

	private final StageRepository stages;

	EntrepriseService(EntrepriseRepository entreprises, StageRepository stages) {
		this.entreprises = entreprises;
		this.stages = stages;
	}

	public List<EntrepriseDto> lister() {
		return entreprises.findAllByOrderByNomAsc().stream().map(EntrepriseMapper::versDto).toList();
	}

	public EntrepriseDto consulter(Long id) {
		return EntrepriseMapper.versDto(charger(id));
	}

	@Transactional
	public EntrepriseDto creer(EntrepriseFormulaire formulaire) {
		verifierNomDisponible(formulaire.nom());
		Entreprise entreprise = new Entreprise(formulaire.nom(), formulaire.secteurActivite(), formulaire.ville());
		copierCoordonnees(formulaire, entreprise);
		return EntrepriseMapper.versDto(entreprises.save(entreprise));
	}

	@Transactional
	public EntrepriseDto modifier(Long id, EntrepriseFormulaire formulaire) {
		Entreprise entreprise = charger(id);
		if (!formulaire.nom().equalsIgnoreCase(entreprise.getNom())) {
			verifierNomDisponible(formulaire.nom());
		}
		entreprise.setNom(formulaire.nom());
		entreprise.setSecteurActivite(formulaire.secteurActivite());
		entreprise.setVille(formulaire.ville());
		copierCoordonnees(formulaire, entreprise);
		return EntrepriseMapper.versDto(entreprise);
	}

	@Transactional
	public void supprimer(Long id) {
		Entreprise entreprise = charger(id);
		if (stages.existsByEntrepriseId(id)) {
			throw new RegleMetierException("Cette entreprise accueille des stages : elle ne peut pas être supprimée.");
		}
		entreprises.delete(entreprise);
	}

	private Entreprise charger(Long id) {
		return entreprises.findById(id)
			.orElseThrow(() -> new RessourceIntrouvableException("Cette entreprise n'existe pas."));
	}

	private void verifierNomDisponible(String nom) {
		if (entreprises.existsByNomIgnoreCase(nom)) {
			throw new ChampInvalideException("nom", "Une entreprise porte déjà ce nom.");
		}
	}

	private static void copierCoordonnees(EntrepriseFormulaire formulaire, Entreprise entreprise) {
		entreprise.setAdresse(formulaire.adresse());
		entreprise.setEmail(formulaire.email());
		entreprise.setTelephone(formulaire.telephone());
	}

}
