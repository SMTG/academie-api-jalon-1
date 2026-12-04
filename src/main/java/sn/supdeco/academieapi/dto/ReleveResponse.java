package sn.supdeco.academieapi.dto;


import java.math.BigDecimal;
import java.util.List;

public record ReleveResponse(String matricule, String nom, String prenom,
                             List<LigneReleve> lignes, BigDecimal moyenne) {

    public record LigneReleve(String coursCode, String intitule, int credits,
                              String anneeUniversitaire, BigDecimal note) {
    }
}
