package tn.iit.gestionstages.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.iit.gestionstages.dto.AvancementRequete;
import tn.iit.gestionstages.dto.DeclarationAvancementDto;
import tn.iit.gestionstages.dto.EtapeDto;
import tn.iit.gestionstages.entity.DeclarationAvancement;
import tn.iit.gestionstages.entity.Etape;
import tn.iit.gestionstages.entity.StatutEtape;
import tn.iit.gestionstages.exception.RegleMetierException;
import tn.iit.gestionstages.exception.RessourceIntrouvableException;
import tn.iit.gestionstages.mapper.StageMapper;
import tn.iit.gestionstages.mapper.SuiviMapper;
import tn.iit.gestionstages.repository.DeclarationAvancementRepository;
import tn.iit.gestionstages.repository.EtapeRepository;

@Service
@Transactional(readOnly = true)
public class EtapeService {

	private final EtapeRepository etapes;

	private final DeclarationAvancementRepository declarations;

	private final AccesStage acces;

	EtapeService(EtapeRepository etapes, DeclarationAvancementRepository declarations, AccesStage acces) {
		this.etapes = etapes;
		this.declarations = declarations;
		this.acces = acces;
	}

	public List<DeclarationAvancementDto> listerDeclarationsPourEtudiant(Long etudiantId) {
		Long stageId = acces.deLEtudiant(etudiantId).getId();
		return declarations.findByEtapeStageIdOrderByDateDeclarationDesc(stageId)
			.stream()
			.map(SuiviMapper::versDto)
			.toList();
	}

	@Transactional
	public DeclarationAvancementDto declarerAvancement(Long etudiantId, Long etapeId, AvancementRequete requete) {
		Etape etape = charger(etapeId);
		acces.verifierEtudiant(etape.getStage(), etudiantId);
		acces.verifierEnCours(etape.getStage());
		if (etape.getStatut() == StatutEtape.VALIDEE) {
			throw new RegleMetierException("Cette étape est validée : son avancement ne change plus.");
		}
		etape.declarerAvancement(requete.pourcentage());
		return SuiviMapper.versDto(declarations.save(new DeclarationAvancement(etape, requete.pourcentage(),
				requete.description(), LocalDateTime.now())));
	}

	@Transactional
	public EtapeDto valider(Long enseignantId, Long etapeId) {
		Etape etape = charger(etapeId);
		acces.verifierEncadrant(etape.getStage(), enseignantId);
		acces.verifierEnCours(etape.getStage());
		etape.motifRefusValidation().ifPresent(motif -> {
			throw new RegleMetierException(motif);
		});
		etape.valider(LocalDateTime.now());
		return StageMapper.versDto(etape);
	}

	private Etape charger(Long id) {
		return etapes.findAvecStageById(id)
			.orElseThrow(() -> new RessourceIntrouvableException("Cette étape n'existe pas."));
	}

}
