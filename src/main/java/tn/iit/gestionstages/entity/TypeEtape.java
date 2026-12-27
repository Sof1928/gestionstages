package tn.iit.gestionstages.entity;

/** Étapes communes à tous les stages, déclarées dans leur ordre de validation. */
public enum TypeEtape {

	CADRAGE("Cadrage du sujet"),
	CONCEPTION("Analyse et conception"),
	REALISATION("Réalisation"),
	RAPPORT("Rédaction du rapport"),
	SOUTENANCE("Préparation de la soutenance");

	private final String libelle;

	TypeEtape(String libelle) {
		this.libelle = libelle;
	}

	public String getLibelle() {
		return libelle;
	}

	public int getOrdre() {
		return ordinal() + 1;
	}

}
