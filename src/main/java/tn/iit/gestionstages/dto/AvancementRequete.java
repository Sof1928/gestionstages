package tn.iit.gestionstages.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AvancementRequete(@NotNull @Min(0) @Max(100) Integer pourcentage,
		@NotBlank @Size(max = 2000) String description) {
}
