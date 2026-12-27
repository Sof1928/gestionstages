package tn.iit.gestionstages.dto;

import java.time.LocalDateTime;

public record LivrableDto(Long id, String titre, String description, String url, LocalDateTime dateDepot) {
}
