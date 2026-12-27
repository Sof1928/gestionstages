package tn.iit.gestionstages.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "enseignants")
public class Enseignant extends Utilisateur {

	@Column(nullable = false, length = 100)
	private String specialite;

	protected Enseignant() {
	}

	public Enseignant(String nom, String prenom, String email, String motDePasse, String specialite) {
		super(nom, prenom, email, motDePasse);
		this.specialite = specialite;
	}

	@Override
	public Role getRole() {
		return Role.ENSEIGNANT;
	}

	public String getSpecialite() {
		return specialite;
	}

	public void setSpecialite(String specialite) {
		this.specialite = specialite;
	}

}
