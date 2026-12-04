package sn.supdeco.academieapi.dto;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record EtudiantRequest(
        @NotBlank(message = "Le matricule est obligatoire")
        @Size(max = 20, message = "Le matricule ne dépasse pas 20 caractères")
        String matricule,
        @NotBlank(message = "Le nom  est obligatoire")
        @Size(max = 150)
        String nom,
        @NotBlank(message = "Le nom  est obligatoire")
        @Size(max = 150)
        String prenom,
        @NotBlank(message = "L'email  est obligatoire")
        @Email(message = "Adresse e-mail invalide")
        @Size(max = 150)
        String email,
        @Past(message = "La date de naissance est obligatoire")
        LocalDate dateNaissance,
        @NotNull(message = "La filière est obligatoire")
        @Positive(message = "Identifiant de filière invalide")
        Long filiereId)
 { }
