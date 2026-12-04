package sn.supdeco.academieapi.dto;

import jakarta.persistence.Column;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import sn.supdeco.academieapi.entity.Etudiant;
import sn.supdeco.academieapi.entity.Filiere;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record EtudiantResponse(Long id, String matricule, String nom, String prenom,
                               String email, LocalDate dateNaissance, Long filiereId, String filiereCode) {
    public static EtudiantResponse from(Etudiant e) {
        return new EtudiantResponse(e.getId(), e.getMatricule(), e.getNom(), e.getPrenom(),
                e.getEmail(), e.getDateNaissance(), e.getFiliere().getId(), e.getFiliere().getCode());
    }
}



