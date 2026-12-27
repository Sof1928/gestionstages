package tn.iit.gestionstages.entity;

public enum StatutReunion {

	PLANIFIEE("Planifiée"),
	TENUE("Tenue"),
	ANNULEE("Annulée");

	private final String libelle;

	StatutReunion(String libelle) {
		this.libelle = libelle;
	}

	public String getLibelle() {
		return libelle;
	}

}
