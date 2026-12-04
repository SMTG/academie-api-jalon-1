package sn.supdeco.academieapi.entity;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.jspecify.annotations.Nullable;

@Data
@NoArgsConstructor
@Entity
@Table(name = "utilisateurs")
public class Utilisateur {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 50)
    private String username; // le matricule pour un étudiant
    @Column(name = "mot_de_passe", nullable = false, length = 100)
    private String motDePasse; // toujours le HASH BCrypt, jamais le clair
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role;
    @Column(nullable = false)
    private boolean actif = true;

    public Utilisateur(String username, String motDePasse, Role role) {
        this.username = username;
        this.motDePasse = motDePasse;
        this.role = role;
    }
}
