package tn.iit.gestionstages.dto;

import jakarta.validation.constraints.NotNull;

public record AffectationFormulaire(@NotNull Long enseignantId) {
}
