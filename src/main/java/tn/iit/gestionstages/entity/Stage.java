package tn.iit.gestionstages.entity;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.CheckConstraint;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "stages",
		uniqueConstraints = @UniqueConstraint(name = "uk_stages_etudiant", columnNames = "etudiant_id"),
		check = @CheckConstraint(name = "ck_stages_dates", constraint = "date_fin > date_debut"))
public class Stage {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, length = 200)
	private String sujet;

	@Column(length = 2000)
	private String description;

	@Column(nullable = false)
	private LocalDate dateDebut;

	@Column(nullable = false)
	private LocalDate dateFin;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private StatutStage statut = StatutStage.PLANIFIE;

	@Column(length = 160)
	private String nomTuteur;

	@Column(length = 150)
	private String emailTuteur;

	// Relation unidirectionnelle : le côté inverse d'un @OneToOne serait chargé même en LAZY.
	@OneToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "etudiant_id", nullable = false, updatable = false)
	private Etudiant etudiant;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "entreprise_id", nullable = false)
	private Entreprise entreprise;

	@OneToMany(mappedBy = "stage", cascade = CascadeType.ALL, orphanRemoval = true)
	@OrderBy("ordre")
	private List<Etape> etapes = new ArrayList<>();

	protected Stage() {
	}

	/** Un stage naît avec toutes ses étapes : aucun appelant ne peut oublier de les créer. */
	public Stage(String sujet, LocalDate dateDebut, LocalDate dateFin, Etudiant etudiant, Entreprise entreprise) {
		this.sujet = sujet;
		this.dateDebut = dateDebut;
		this.dateFin = dateFin;
		this.etudiant = etudiant;
		this.entreprise = entreprise;
		for (TypeEtape type : TypeEtape.values()) {
			etapes.add(new Etape(this, type));
		}
	}

	public Long getId() {
		return id;
	}

	public String getSujet() {
		return sujet;
	}

	public void setSujet(String sujet) {
		this.sujet = sujet;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public LocalDate getDateDebut() {
		return dateDebut;
	}

	public void setDateDebut(LocalDate dateDebut) {
		this.dateDebut = dateDebut;
	}

	public LocalDate getDateFin() {
		return dateFin;
	}

	public void setDateFin(LocalDate dateFin) {
		this.dateFin = dateFin;
	}

	public StatutStage getStatut() {
		return statut;
	}

	public void setStatut(StatutStage statut) {
		this.statut = statut;
	}

	public String getNomTuteur() {
		return nomTuteur;
	}

	public void setNomTuteur(String nomTuteur) {
		this.nomTuteur = nomTuteur;
	}

	public String getEmailTuteur() {
		return emailTuteur;
	}

	public void setEmailTuteur(String emailTuteur) {
		this.emailTuteur = emailTuteur;
	}

	public Etudiant getEtudiant() {
		return etudiant;
	}

	public Entreprise getEntreprise() {
		return entreprise;
	}

	public void setEntreprise(Entreprise entreprise) {
		this.entreprise = entreprise;
	}

	/** Pourcentage d'étapes validées. */
	public int getProgression() {
		long validees = etapes.stream().filter(etape -> etape.getStatut() == StatutEtape.VALIDEE).count();
		return (int) (validees * 100 / etapes.size());
	}

	public List<Etape> getEtapes() {
		return Collections.unmodifiableList(etapes);
	}

}
