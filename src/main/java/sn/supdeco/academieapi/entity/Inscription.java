package sn.supdeco.academieapi.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name="inscriptions",
        uniqueConstraints = @UniqueConstraint(
        columnNames = {"etudiant_id", "cours_id", "annee_universitaire"}))
public class Inscription {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(precision = 4, scale = 2)
    private BigDecimal note;

    @Column(name = "annee_universitaire", nullable = false, length = 9)
    private String anneeUniversitaire;

    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name = "etudiant_id")
    private Etudiant etudiant;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cours_id")
    private Cours cours;


    public Inscription(Etudiant etudiant, Cours cours, String anneeUniversitaire) {
        this.etudiant = etudiant;
        this.cours = cours;
        this.anneeUniversitaire = anneeUniversitaire;
    }

}
