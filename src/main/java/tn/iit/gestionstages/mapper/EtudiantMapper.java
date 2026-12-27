package tn.iit.gestionstages.mapper;

import tn.iit.gestionstages.dto.EtudiantDto;
import tn.iit.gestionstages.dto.EtudiantFormulaire;
import tn.iit.gestionstages.entity.Enseignant;
import tn.iit.gestionstages.entity.Etudiant;

public final class EtudiantMapper {

	private EtudiantMapper() {
	}

	public static EtudiantDto versDto(Etudiant etudiant) {
		Enseignant encadrant = etudiant.getEncadrant();
		return new EtudiantDto(etudiant.getId(), etudiant.getNom(), etudiant.getPrenom(), etudiant.getEmail(),
				etudiant.getMatricule(), etudiant.getFiliere(), etudiant.getNiveau(), etudiant.isActif(),
				encadrant == null ? null : encadrant.getId(), encadrant == null ? null : encadrant.getNomComplet(),
				encadrant == null ? null : encadrant.getEmail());
	}

	/** Préremplit la page de modification ; le mot de passe n'est jamais renvoyé au navigateur. */
	public static EtudiantFormulaire versFormulaire(EtudiantDto etudiant) {
		return new EtudiantFormulaire(etudiant.nom(), etudiant.prenom(), etudiant.email(), "", etudiant.matricule(),
				etudiant.filiere(), etudiant.niveau());
	}

}
