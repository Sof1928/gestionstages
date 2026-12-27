package tn.iit.gestionstages.entity;

public enum StatutStage {

	PLANIFIE("Planifié"),
	EN_COURS("En cours"),
	TERMINE("Terminé");

	private final String libelle;

	StatutStage(String libelle) {
		this.libelle = libelle;
	}

	public String getLibelle() {
		return libelle;
	}

}
