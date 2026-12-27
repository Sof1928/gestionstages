package tn.iit.gestionstages.entity;

import java.time.LocalDateTime;
import java.util.Optional;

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
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

@Entity
@Table(name = "etapes",
		uniqueConstraints = @UniqueConstraint(name = "uk_etapes_stage_type", columnNames = { "stage_id", "type" }))
public class Etape {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "stage_id", nullable = false, updatable = false)
	private Stage stage;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, updatable = false)
	private TypeEtape type;

	// Le type est enregistré en texte : trier dessus donnerait l'ordre alphabétique.
	@Column(nullable = false, updatable = false)
	private int ordre;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private StatutEtape statut = StatutEtape.A_FAIRE;

	/** Dernier pourcentage déclaré par l'étudiant ; l'historique est dans DeclarationAvancement. */
	@Min(0)
	@Max(100)
	@Column(nullable = false)
	private int avancement;

	private LocalDateTime dateValidation;

	protected Etape() {
	}

	Etape(Stage stage, TypeEtape type) {
		this.stage = stage;
		this.type = type;
		this.ordre = type.getOrdre();
	}

	public void declarerAvancement(int pourcentage) {
		this.avancement = pourcentage;
		this.statut = StatutEtape.EN_COURS;
	}

	public void valider(LocalDateTime date) {
		this.statut = StatutEtape.VALIDEE;
		this.dateValidation = date;
	}

	/** Raison pour laquelle l'étape ne peut pas être validée, ou vide si elle peut l'être. */
	public Optional<String> motifRefusValidation() {
		if (statut == StatutEtape.VALIDEE) {
			return Optional.of("Cette étape est déjà validée.");
		}
		if (avancement < 100) {
			return Optional.of("L'étudiant doit d'abord déclarer cette étape à 100 %.");
		}
		boolean precedentesValidees = stage.getEtapes()
			.stream()
			.filter(etape -> etape.ordre < ordre)
			.allMatch(etape -> etape.statut == StatutEtape.VALIDEE);
		return precedentesValidees ? Optional.empty()
				: Optional.of("Les étapes précédentes doivent être validées d'abord.");
	}

	public Long getId() {
		return id;
	}

	public Stage getStage() {
		return stage;
	}

	public TypeEtape getType() {
		return type;
	}

	public int getOrdre() {
		return ordre;
	}

	public StatutEtape getStatut() {
		return statut;
	}

	public int getAvancement() {
		return avancement;
	}

	public LocalDateTime getDateValidation() {
		return dateValidation;
	}

}
