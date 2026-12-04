package sn.supdeco.academieapi.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record  InscriptionRequest(@NotNull Long etudiantId, @NotNull Long coursId,
@NotBlank @Pattern(regexp = "\\d{4}-\\d{4}") String anneeUniversitaire) { }

