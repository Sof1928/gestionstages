package tn.iit.gestionstages.mapper;

import tn.iit.gestionstages.dto.EntrepriseDto;
import tn.iit.gestionstages.dto.EntrepriseFormulaire;
import tn.iit.gestionstages.entity.Entreprise;

public final class EntrepriseMapper {

	private EntrepriseMapper() {
	}

	public static EntrepriseDto versDto(Entreprise entreprise) {
		return new EntrepriseDto(entreprise.getId(), entreprise.getNom(), entreprise.getSecteurActivite(),
				entreprise.getAdresse(), entreprise.getVille(), entreprise.getEmail(), entreprise.getTelephone());
	}

	public static EntrepriseFormulaire versFormulaire(EntrepriseDto entreprise) {
		return new EntrepriseFormulaire(entreprise.nom(), entreprise.secteurActivite(), entreprise.adresse(),
				entreprise.ville(), entreprise.email(), entreprise.telephone());
	}

}
