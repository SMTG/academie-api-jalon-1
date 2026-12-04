package sn.supdeco.academieapi.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;
import sn.supdeco.academieapi.entity.Etudiant;
import sn.supdeco.academieapi.entity.Filiere;

@DataJpaTest
@ActiveProfiles("test")
class EtudiantRepositoryTest {

    @Autowired EtudiantRepository etudiants;
    @Autowired FiliereRepository filieres;

    private Etudiant creer(String matricule, String nom, Filiere f) {
        Etudiant e = new Etudiant();
        e.setMatricule(matricule);
        e.setNom(nom);
        e.setPrenom("Test");
        e.setEmail(matricule.toLowerCase() + "@supdeco.sn");
        e.setDateNaissance(LocalDate.of(2002, 1, 1));
        e.setFiliere(f);
        return etudiants.save(e);
    }

    @Test
    void retrouveParMatriculeEtFiltreParFiliere() {
        Filiere gl = new Filiere();
        gl.setCode("GL");
        gl.setLibelle("Génie Logiciel");
        gl = filieres.save(gl);
        Filiere rs = new Filiere();
        rs.setCode("RS");
        rs.setLibelle("Réseaux");
        rs = filieres.save(rs);
        creer("GL-1", "Diallo", gl);
        creer("RS-1", "Ba", rs);

        assertThat(etudiants.findByMatricule("GL-1")).isPresent();
        assertThat(etudiants.existsByEmail("gl-1@supdeco.sn")).isTrue();
        var page = etudiants.findByFiliereCode("GL", PageRequest.of(0, 10));
        assertThat(page.getTotalElements()).isEqualTo(1);
        assertThat(page.getContent().get(0).getNom()).isEqualTo("Diallo");
    }
}
