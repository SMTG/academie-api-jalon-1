package sn.supdeco.academieapi.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import sn.supdeco.academieapi.entity.Inscription;

import java.util.List;

public interface InscriptionRepository extends JpaRepository<Inscription, Long> {

    boolean existsByEtudiantIdAndCoursIdAndAnneeUniversitaire(Long etudiantid, Long coursId, String anneeUniversitaire);

    boolean existsByCoursId(Long coursId);
    boolean existsByEtudiantId(Long etudiantId);


    @Query("select i from Inscription i join fetch i.cours "
            + "where i.etudiant.id = :etudiantId order by i.anneeUniversitaire desc")
    List<Inscription> findDetailleesParEtudiant(@Param("etudiantId") Long etudiantId);

    @Query("select avg(i.note) from Inscription i "
            + "where i.cours.id = :coursId and i.note is not null")
    Double moyenneDuCours(@Param("coursId") Long courId);


}
