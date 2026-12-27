package tn.iit.gestionstages.dto;

import java.time.LocalDateTime;

import tn.iit.gestionstages.entity.TypeObservation;

public record ObservationDto(Long id, TypeObservation type, String libelleType, String contenu,
		LocalDateTime dateCreation, String auteur) {
}
