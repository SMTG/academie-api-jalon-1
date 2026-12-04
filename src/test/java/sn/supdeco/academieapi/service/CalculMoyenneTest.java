package sn.supdeco.academieapi.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import sn.supdeco.academieapi.entity.Cours;
import sn.supdeco.academieapi.entity.Etudiant;
import sn.supdeco.academieapi.entity.Inscription;


class CalculMoyenneTest {

    private Inscription inscription(int credits, String note) {
        Cours c = new Cours();
        c.setCode("C" + credits);
        c.setCredits(credits);
        Inscription i = new Inscription(new Etudiant(), c, "2026-2027");
        if (note != null) {
            i.setNote(new BigDecimal(note));
        }
        return i;
    }

    @Test
    void moyennePondereeParLesCredits() {
        var liste = List.of(inscription(6, "15"), inscription(4, "10"));
        // (15*6 + 10*4) / 10 = 13.00
        assertThat(CalculMoyenne.ponderee(liste)).contains(new BigDecimal("13.00"));
    }

    @Test
    void ignoreLesNotesAbsentes() {
        var liste = List.of(inscription(6, "12"), inscription(4, null));
        assertThat(CalculMoyenne.ponderee(liste)).contains(new BigDecimal("12.00"));
    }

    @Test
    void videSiAucuneNote() {
        assertThat(CalculMoyenne.ponderee(List.of(inscription(4, null)))).isEmpty();
        assertThat(CalculMoyenne.ponderee(List.of())).isEmpty();
    }
}
