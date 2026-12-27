package tn.iit.gestionstages.entity;

import java.time.LocalDateTime;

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
import jakarta.persistence.Table;

@Entity
@Table(name = "observations")
public class Observation {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "stage_id", nullable = false, updatable = false)
	private Stage stage;

	// Conservé sur l'observation : l'encadrant de l'étudiant peut changer en cours de stage.
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "auteur_id", nullable = false, updatable = false)
	private Enseignant auteur;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private TypeObservation type;

	@Column(nullable = false, length = 2000)
	private String contenu;

	@Column(nullable = false, updatable = false)
	private LocalDateTime dateCreation;

	protected Observation() {
	}

	public Observation(Stage stage, Enseignant auteur, TypeObservation type, String contenu,
			LocalDateTime dateCreation) {
		this.stage = stage;
		this.auteur = auteur;
		this.type = type;
		this.contenu = contenu;
		this.dateCreation = dateCreation;
	}

	public Long getId() {
		return id;
	}

	public Stage getStage() {
		return stage;
	}

	public Enseignant getAuteur() {
		return auteur;
	}

	public TypeObservation getType() {
		return type;
	}

	public String getContenu() {
		return contenu;
	}

	public LocalDateTime getDateCreation() {
		return dateCreation;
	}

}
