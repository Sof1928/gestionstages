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
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

/** Trace d'une déclaration : elle n'est jamais modifiée après sa création. */
@Entity
@Table(name = "declarations_avancement")
public class DeclarationAvancement {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "etape_id", nullable = false, updatable = false)
	private Etape etape;

	@Min(0)
	@Max(100)
	@Column(nullable = false, updatable = false)
	private int pourcentage;

	@Column(nullable = false, updatable = false, length = 2000)
	private String description;

	@Column(nullable = false, updatable = false)
	private LocalDateTime dateDeclaration;

	protected DeclarationAvancement() {
	}

	public DeclarationAvancement(Etape etape, int pourcentage, String description, LocalDateTime dateDeclaration) {
		this.etape = etape;
		this.pourcentage = pourcentage;
		this.description = description;
		this.dateDeclaration = dateDeclaration;
	}

	public Long getId() {
		return id;
	}

	public Etape getEtape() {
		return etape;
	}

	public int getPourcentage() {
		return pourcentage;
	}

	public String getDescription() {
		return description;
	}

	public LocalDateTime getDateDeclaration() {
		return dateDeclaration;
	}

}
