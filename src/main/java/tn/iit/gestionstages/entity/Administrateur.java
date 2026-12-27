package tn.iit.gestionstages.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "administrateurs")
public class Administrateur extends Utilisateur {

	protected Administrateur() {
	}

	public Administrateur(String nom, String prenom, String email, String motDePasse) {
		super(nom, prenom, email, motDePasse);
	}

	@Override
	public Role getRole() {
		return Role.ADMIN;
	}

}
