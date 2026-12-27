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
@Table(name = "reunions")
public class Reunion {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "stage_id", nullable = false, updatable = false)
	private Stage stage;

	@Column(nullable = false)
	private LocalDateTime dateHeure;

	/** Salle ou lien de visioconférence. */
	@Column(nullable = false, length = 300)
	private String lieu;

	@Column(nullable = false, length = 500)
	private String ordreDuJour;

	@Column(length = 2000)
	private String compteRendu;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private StatutReunion statut = StatutReunion.PLANIFIEE;

	protected Reunion() {
	}

	public Reunion(Stage stage, LocalDateTime dateHeure, String lieu, String ordreDuJour) {
		this.stage = stage;
		this.dateHeure = dateHeure;
		this.lieu = lieu;
		this.ordreDuJour = ordreDuJour;
	}

	public Long getId() {
		return id;
	}

	public Stage getStage() {
		return stage;
	}

	public LocalDateTime getDateHeure() {
		return dateHeure;
	}

	public void setDateHeure(LocalDateTime dateHeure) {
		this.dateHeure = dateHeure;
	}

	public String getLieu() {
		return lieu;
	}

	public void setLieu(String lieu) {
		this.lieu = lieu;
	}

	public String getOrdreDuJour() {
		return ordreDuJour;
	}

	public void setOrdreDuJour(String ordreDuJour) {
		this.ordreDuJour = ordreDuJour;
	}

	public String getCompteRendu() {
		return compteRendu;
	}

	public void setCompteRendu(String compteRendu) {
		this.compteRendu = compteRendu;
	}

	public StatutReunion getStatut() {
		return statut;
	}

	public void setStatut(StatutReunion statut) {
		this.statut = statut;
	}

}
