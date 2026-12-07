package tn.esprit.backend.dto;

public record EquipeRequest(Long id, String nom, String specialite, EntityReferenceRequest entreprise) {
}