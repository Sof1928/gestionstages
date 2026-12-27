package tn.iit.gestionstages.entity;

import java.util.Locale;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "utilisateurs",
		uniqueConstraints = @UniqueConstraint(name = "uk_utilisateurs_email", columnNames = "email"))
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class Utilisateur {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, length = 80)
	private String nom;

	@Column(nullable = false, length = 80)
	private String prenom;

	@Column(nullable = false, length = 150)
	private String email;

	@Column(nullable = false, length = 100)
	private String motDePasse;

	@Column(nullable = false)
	private boolean actif = true;

	protected Utilisateur() {
	}

	protected Utilisateur(String nom, String prenom, String email, String motDePasse) {
		this.nom = nom;
		this.prenom = prenom;
		this.email = normaliserEmail(email);
		this.motDePasse = motDePasse;
	}

	/** Le rôle dépend de la classe : il ne peut donc pas contredire le type du compte. */
	public abstract Role getRole();

	/** L'email sert d'identifiant de connexion : sa casse ne doit pas créer deux comptes. */
	public static String normaliserEmail(String email) {
		return email == null ? null : email.trim().toLowerCase(Locale.ROOT);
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

	public String getPrenom() {
		return prenom;
	}

	public void setPrenom(String prenom) {
		this.prenom = prenom;
	}

	public String getNomComplet() {
		return prenom + " " + nom;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = normaliserEmail(email);
	}

	public String getMotDePasse() {
		return motDePasse;
	}

	public void setMotDePasse(String motDePasse) {
		this.motDePasse = motDePasse;
	}

	public boolean isActif() {
		return actif;
	}

	public void setActif(boolean actif) {
		this.actif = actif;
	}

}
