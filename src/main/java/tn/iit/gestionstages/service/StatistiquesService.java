package tn.iit.gestionstages.service;

import java.util.List;
import java.util.stream.Stream;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.iit.gestionstages.dto.StatistiqueDto;
import tn.iit.gestionstages.dto.StatistiquesDto;
import tn.iit.gestionstages.entity.StatutEtape;
import tn.iit.gestionstages.entity.StatutStage;
import tn.iit.gestionstages.repository.EtapeRepository;
import tn.iit.gestionstages.repository.EtudiantRepository;
import tn.iit.gestionstages.repository.StageRepository;

/** Les comptages sont faits par la base : aucune entité n'est chargée. */
@Service
@Transactional(readOnly = true)
public class StatistiquesService {

	private final StageRepository stages;

	private final EtudiantRepository etudiants;

	private final EtapeRepository etapes;

	StatistiquesService(StageRepository stages, EtudiantRepository etudiants, EtapeRepository etapes) {
		this.stages = stages;
		this.etudiants = etudiants;
		this.etapes = etapes;
	}

	public StatistiquesDto calculer() {
		long nombreEtudiants = etudiants.count();
		long nombreStages = stages.count();
		List<StatistiqueDto> parStatut = Stream.of(StatutStage.values())
			.map(statut -> new StatistiqueDto(statut.getLibelle(), stages.countByStatut(statut)))
			.toList();
		List<StatistiqueDto> parEntreprise = stages.compterParEntreprise()
			.stream()
			.map(ligne -> new StatistiqueDto(ligne.getLibelle(), ligne.getNombre()))
			.toList();
		// Un étudiant a au plus un stage : la différence donne les étudiants sans stage.
		return new StatistiquesDto(nombreEtudiants, nombreEtudiants - nombreStages, etudiants.countByEncadrantIsNull(),
				nombreStages, progressionMoyenne(), parStatut, parEntreprise);
	}

	// Tous les stages ont le même nombre d'étapes : la part globale est aussi la moyenne des stages.
	private long progressionMoyenne() {
		long total = etapes.count();
		return total == 0 ? 0 : Math.round(etapes.countByStatut(StatutEtape.VALIDEE) * 100.0 / total);
	}

}
