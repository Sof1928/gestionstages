package tn.iit.gestionstages.dto;

public record EtudiantDto(Long id, String nom, String prenom, String email, String matricule, String filiere,
		String niveau, boolean actif, Long encadrantId, String nomEncadrant, String emailEncadrant) {
}
