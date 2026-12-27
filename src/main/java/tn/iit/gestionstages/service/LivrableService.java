package tn.iit.gestionstages.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.iit.gestionstages.dto.LivrableDto;
import tn.iit.gestionstages.dto.LivrableRequete;
import tn.iit.gestionstages.entity.Livrable;
import tn.iit.gestionstages.entity.Stage;
import tn.iit.gestionstages.exception.RessourceIntrouvableException;
import tn.iit.gestionstages.mapper.SuiviMapper;
import tn.iit.gestionstages.repository.LivrableRepository;

@Service
@Transactional(readOnly = true)
public class LivrableService {

	private final LivrableRepository livrables;

	private final AccesStage acces;

	LivrableService(LivrableRepository livrables, AccesStage acces) {
		this.livrables = livrables;
		this.acces = acces;
	}

	public List<LivrableDto> listerPourEtudiant(Long etudiantId) {
		Long stageId = acces.deLEtudiant(etudiantId).getId();
		return livrables.findByStageIdOrderByDateDepotDesc(stageId).stream().map(SuiviMapper::versDto).toList();
	}

	@Transactional
	public LivrableDto deposer(Long etudiantId, LivrableRequete requete) {
		Stage stage = acces.deLEtudiant(etudiantId);
		acces.verifierEnCours(stage);
		return SuiviMapper.versDto(livrables.save(new Livrable(stage, requete.titre(), requete.description(),
				requete.url(), LocalDateTime.now())));
	}

	@Transactional
	public LivrableDto modifier(Long etudiantId, Long livrableId, LivrableRequete requete) {
		Livrable livrable = chargerModifiable(etudiantId, livrableId);
		livrable.setTitre(requete.titre());
		livrable.setDescription(requete.description());
		livrable.setUrl(requete.url());
		return SuiviMapper.versDto(livrable);
	}

	@Transactional
	public void supprimer(Long etudiantId, Long livrableId) {
		livrables.delete(chargerModifiable(etudiantId, livrableId));
	}

	private Livrable chargerModifiable(Long etudiantId, Long livrableId) {
		Livrable livrable = livrables.findAvecStageById(livrableId)
			.orElseThrow(() -> new RessourceIntrouvableException("Ce livrable n'existe pas."));
		acces.verifierEtudiant(livrable.getStage(), etudiantId);
		acces.verifierEnCours(livrable.getStage());
		return livrable;
	}

}
