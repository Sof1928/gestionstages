package tn.iit.gestionstages.dto;

import java.time.LocalDateTime;

public record DeclarationAvancementDto(Long id, Long etapeId, String etape, int pourcentage, String description,
		LocalDateTime dateDeclaration) {
}
