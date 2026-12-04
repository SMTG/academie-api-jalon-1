package sn.supdeco.academieapi.dto;

import sn.supdeco.academieapi.entity.Cours;

public record CoursResponse(Long id, String code, String intitule, int credits) {
    public static CoursResponse from(Cours c) {
        return new CoursResponse(c.getId(), c.getCode(), c.getIntitule(), c.getCredits());
    }
}
