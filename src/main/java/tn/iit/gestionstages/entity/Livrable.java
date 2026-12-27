package tn.iit.gestionstages.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "livrables")
public class Livrable {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "stage_id", nullable = false, updatable = false)
	private Stage stage;

	@Column(nullable = false, length = 150)
	private String titre;

	@Column(length = 2000)
	private String description;

	@Column(length = 500)
	private String url;

	@Column(nullable = false, updatable = false)
	private LocalDateTime dateDepot;

	protected Livrable() {
	}

	public Livrable(Stage stage, String titre, String description, String url, LocalDateTime dateDepot) {
		this.stage = stage;
		this.titre = titre;
		this.description = description;
		this.url = url;
		this.dateDepot = dateDepot;
	}

	public Long getId() {
		return id;
	}

	public Stage getStage() {
		return stage;
	}

	public String getTitre() {
		return titre;
	}

	public void setTitre(String titre) {
		this.titre = titre;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getUrl() {
		return url;
	}

	public void setUrl(String url) {
		this.url = url;
	}

	public LocalDateTime getDateDepot() {
		return dateDepot;
	}

}
