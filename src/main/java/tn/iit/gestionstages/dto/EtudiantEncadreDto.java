package tn.iit.gestionstages.dto;

/** @param stage null si l'étudiant n'a pas encore de stage */
public record EtudiantEncadreDto(EtudiantDto etudiant, StageDto stage) {
}
