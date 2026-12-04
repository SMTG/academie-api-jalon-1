package sn.supdeco.academieapi.config;




import java.math.BigDecimal;
import java.time.LocalDate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import sn.supdeco.academieapi.entity.*;
import sn.supdeco.academieapi.repository.*;


/** Jeu de données de démonstration. Actif seulement si app.demo-data.enabled=true. */
@Component
@ConditionalOnProperty(name = "app.demo-data.enabled", havingValue = "true")
public class DonneesInitiales implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DonneesInitiales.class);
    private static final String ANNEE = "2026-2027";

    private final FiliereRepository filieres;
    private final CoursRepository cours;
    private final EtudiantRepository etudiants;
    private final InscriptionRepository inscriptions;

    private final UtilisateurRepository utilisateurs;
    private final PasswordEncoder passwordEncoder;

    public DonneesInitiales(FiliereRepository filieres, CoursRepository cours, EtudiantRepository etudiants, InscriptionRepository inscriptions, UtilisateurRepository utilisateurs, PasswordEncoder passwordEncoder) {
        this.filieres = filieres;
        this.cours = cours;
        this.etudiants = etudiants;
        this.inscriptions = inscriptions;
        this.utilisateurs = utilisateurs;
        this.passwordEncoder = passwordEncoder;
    }


    @Override
    @Transactional
    public void run(ApplicationArguments args) {

        creerSiAbsent("admin", "Admin@2026", Role.ADMIN);
        creerSiAbsent("gueye", "Gueye@2026", Role.ENSEIGNANT);
        creerSiAbsent("GL-2026-001", "Etudiant@2026", Role.ETUDIANT);

        Filiere gl = filiere("GL", "Génie Logiciel");
        Filiere rs = filiere("RS", "Réseaux et Systèmes");

        Cours web = cours("GL-M1-WEB", "Développement Web Full-Stack", 6);
        Cours bd = cours("GL-M1-BD", "Bases de données avancées", 4);
        Cours uml = cours("GL-M1-UML", "Modélisation UML", 4);
        Cours res = cours("RS-M1-RES", "Administration réseaux", 5);

        Etudiant moussa = etudiant("GL-2026-001", "Diallo", "Moussa", "moussa.diallo@supdeco.sn",
                LocalDate.of(2002, 3, 14), gl);
        Etudiant fatou = etudiant("GL-2026-002", "Ndiaye", "Fatou", "fatou.ndiaye@supdeco.sn",
                LocalDate.of(2001, 11, 2), gl);
        Etudiant ibrahima = etudiant("GL-2026-003", "Sow", "Ibrahima", "ibrahima.sow@supdeco.sn",
                LocalDate.of(2002, 7, 21), gl);
        Etudiant aissatou = etudiant("RS-2026-001", "Ba", "Aïssatou", "aissatou.ba@supdeco.sn",
                LocalDate.of(2001, 5, 9), rs);

        inscrire(moussa, web, "15.50");
        inscrire(moussa, bd, "12.00");
        inscrire(moussa, uml, null);
        inscrire(fatou, web, "17.00");
        inscrire(fatou, uml, "14.25");
        inscrire(ibrahima, web, "09.50");
        inscrire(aissatou, res, "13.00");

    }

    private Filiere filiere(String code, String libelle) {
        Filiere f = new Filiere();
        f.setCode(code);
        f.setLibelle(libelle);
        return filieres.save(f);
    }

    private Cours cours(String code, String intitule, int credits) {
        Cours c = new Cours();
        c.setCode(code);
        c.setIntitule(intitule);
        c.setCredits(credits);
        return cours.save(c);
    }

    private Etudiant etudiant(String matricule, String nom, String prenom, String email,
                              LocalDate naissance, Filiere filiere) {
        Etudiant e = new Etudiant();
        e.setMatricule(matricule);
        e.setNom(nom);
        e.setPrenom(prenom);
        e.setEmail(email);
        e.setDateNaissance(naissance);
        e.setFiliere(filiere);
        return etudiants.save(e);
    }

    private void inscrire(Etudiant e, Cours c, String note) {
        Inscription i = new Inscription(e, c, ANNEE);
        if (note != null) {
            i.setNote(new BigDecimal(note));
        }
        inscriptions.save(i);
    }

    // Pour creation de compte de Test by SMTG
    private void creerSiAbsent(String username, String motDePasse, Role role) {
        if (!utilisateurs.existsByUsername(username)) {
            utilisateurs.save(new Utilisateur(username, passwordEncoder.encode(motDePasse), role));
        }
    }

}
