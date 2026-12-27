package tn.iit.gestionstages.mapper;

import tn.iit.gestionstages.dto.EnseignantDto;
import tn.iit.gestionstages.dto.EnseignantFormulaire;
import tn.iit.gestionstages.entity.Enseignant;

public final class EnseignantMapper {

	private EnseignantMapper() {
	}

	public static EnseignantDto versDto(Enseignant enseignant) {
		return new EnseignantDto(enseignant.getId(), enseignant.getNom(), enseignant.getPrenom(),
				enseignant.getEmail(), enseignant.getSpecialite(), enseignant.isActif());
	}

	/** Préremplit la page de modification ; le mot de passe n'est jamais renvoyé au navigateur. */
	public static EnseignantFormulaire versFormulaire(EnseignantDto enseignant) {
		return new EnseignantFormulaire(enseignant.nom(), enseignant.prenom(), enseignant.email(), "",
				enseignant.specialite());
	}

}
