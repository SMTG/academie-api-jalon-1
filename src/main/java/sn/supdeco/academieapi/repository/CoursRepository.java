package sn.supdeco.academieapi.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sn.supdeco.academieapi.entity.Cours;

import java.util.List;
import java.util.Optional;


public interface CoursRepository  extends JpaRepository<Cours, Long> {
    List<Cours> findAll();
     Optional<Cours> findById(Long id);
     boolean existsByCode(String code);
    boolean existsByCodeAndIdNot(String code, Long id);
    List<Cours> findByCredits(int credits);
    Cours save(Cours cours);

     void deleteById(Long id);
}
