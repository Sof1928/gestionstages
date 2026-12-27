package tn.iit.gestionstages.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import tn.iit.gestionstages.entity.TypeObservation;

public record ObservationFormulaire(@NotNull TypeObservation type, @NotBlank @Size(max = 2000) String contenu) {
}
