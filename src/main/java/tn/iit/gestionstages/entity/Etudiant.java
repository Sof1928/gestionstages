package tn.iit.gestionstages.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "etudiants",
		uniqueConstraints = @UniqueConstraint(name = "uk_etudiants_matricule", columnNames = "matricule"))
public class Etudiant extends Utilisateur {

	@Column(nullable = false, length = 20)
	private String matricule;

	@Column(nullable = false, length = 100)
	private String filiere;

	@Column(nullable = false, length = 50)
	private String niveau;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "encadrant_id")
	private Enseignant encadrant;

	protected Etudiant() {
	}

	public Etudiant(String nom, String prenom, String email, String motDePasse, String matricule, String filiere,
			String niveau) {
		super(nom, prenom, email, motDePasse);
		this.matricule = matricule;
		this.filiere = filiere;
		this.niveau = niveau;
	}

	@Override
	public Role getRole() {
		return Role.ETUDIANT;
	}

	public String getMatricule() {
		return matricule;
	}

	public void setMatricule(String matricule) {
		this.matricule = matricule;
	}

	public String getFiliere() {
		return filiere;
	}

	public void setFiliere(String filiere) {
		this.filiere = filiere;
	}

	public String getNiveau() {
		return niveau;
	}

	public void setNiveau(String niveau) {
		this.niveau = niveau;
	}

	public Enseignant getEncadrant() {
		return encadrant;
	}

	public void setEncadrant(Enseignant encadrant) {
		this.encadrant = encadrant;
	}

}
