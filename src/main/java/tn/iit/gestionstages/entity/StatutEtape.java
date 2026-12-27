package tn.iit.gestionstages.entity;

public enum StatutEtape {

	A_FAIRE("À faire"),
	EN_COURS("En cours"),
	VALIDEE("Validée");

	private final String libelle;

	StatutEtape(String libelle) {
		this.libelle = libelle;
	}

	public String getLibelle() {
		return libelle;
	}

}
