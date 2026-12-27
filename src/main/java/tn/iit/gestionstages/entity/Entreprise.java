package tn.iit.gestionstages.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "entreprises",
		uniqueConstraints = @UniqueConstraint(name = "uk_entreprises_nom", columnNames = "nom"))
public class Entreprise {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, length = 150)
	private String nom;

	@Column(nullable = false, length = 100)
	private String secteurActivite;

	@Column(length = 200)
	private String adresse;

	@Column(nullable = false, length = 80)
	private String ville;

	@Column(length = 150)
	private String email;

	@Column(length = 20)
	private String telephone;

	protected Entreprise() {
	}

	public Entreprise(String nom, String secteurActivite, String ville) {
		this.nom = nom;
		this.secteurActivite = secteurActivite;
		this.ville = ville;
	}

	public Long getId() {
		return id;
	}

	public String getNom() {
		return nom;
	}

	public void setNom(String nom) {
		this.nom = nom;
	}

	public String getSecteurActivite() {
		return secteurActivite;
	}

	public void setSecteurActivite(String secteurActivite) {
		this.secteurActivite = secteurActivite;
	}

	public String getAdresse() {
		return adresse;
	}

	public void setAdresse(String adresse) {
		this.adresse = adresse;
	}

	public String getVille() {
		return ville;
	}

	public void setVille(String ville) {
		this.ville = ville;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getTelephone() {
		return telephone;
	}

	public void setTelephone(String telephone) {
		this.telephone = telephone;
	}

}
