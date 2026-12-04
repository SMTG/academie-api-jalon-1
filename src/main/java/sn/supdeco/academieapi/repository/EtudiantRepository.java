package sn.supdeco.academieapi.repository;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import sn.supdeco.academieapi.entity.Etudiant;

import java.util.List;
import java.util.Optional;


public interface EtudiantRepository extends JpaRepository<Etudiant, Long> {

     Optional<Etudiant> findByMatricule(String matricule) ;
     boolean existsByMatricule(String matricule);

     boolean existsByEmail(String email);

     boolean existsByMatriculeAndIdNot(@NotBlank(message = "Le matricule est obligatoire") @Size(max = 20, message = "Le matricule ne dépasse pas 20 caractères") String matricule, Long id);

     boolean existsByEmailAndIdNot(@NotBlank(message = "L'email  est obligatoire") @Size(max = 150) String email, Long id);

     List<Etudiant> findByNomContainingIgnoreCase(String nom);

     @EntityGraph(attributePaths = "filiere")
     Page<Etudiant> findAll(Pageable pageable);

     @EntityGraph(attributePaths = "filiere")
      Page<Etudiant> findByFiliereCode(String code , Pageable pageable );

     @EntityGraph(attributePaths = "filiere")
     Optional<Etudiant> findWithFiliereById(Long id);


}
