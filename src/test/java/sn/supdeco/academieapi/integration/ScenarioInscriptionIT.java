package sn.supdeco.academieapi.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import sn.supdeco.academieapi.entity.Role;
import sn.supdeco.academieapi.entity.Utilisateur;
import sn.supdeco.academieapi.repository.UtilisateurRepository;


/** Scénario de bout en bout : connexion, création, inscription, doublon, relevé étudiant. */
@SpringBootTest
@AutoConfigureMockMvc                 // depuis Spring Boot 4, MockMvc doit être demandé
@ActiveProfiles("test")
class ScenarioInscriptionIT {

    @Autowired
    MockMvc mvc;
    @Autowired
    UtilisateurRepository utilisateurs;
    @Autowired
    PasswordEncoder encoder;

    private ResultActions appel(org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder req,
                                String jeton, String json) throws Exception {
        if (jeton != null) {
            req.header(HttpHeaders.AUTHORIZATION, "Bearer " + jeton);
        }
        if (json != null) {
            req.contentType(MediaType.APPLICATION_JSON).content(json);
        }
        return mvc.perform(req);
    }

    private String lire(ResultActions r, String chemin) throws Exception {
        return String.valueOf((Object) JsonPath.read(
                r.andReturn().getResponse().getContentAsString(), chemin));
    }

    private String connexion(String username, String mdp) throws Exception {
        ResultActions r = appel(post("/api/auth/login"), null,
                "{\"username\":\"" + username + "\",\"motDePasse\":\"" + mdp + "\"}")
                .andExpect(status().isOk());
        return lire(r, "$.accessToken");
    }

    @Test
    void parcoursComplet() throws Exception {
        utilisateurs.save(new Utilisateur("admin-it", encoder.encode("Admin#2026"), Role.ADMIN));
        utilisateurs.save(new Utilisateur("GL-IT-001", encoder.encode("Etu#2026"), Role.ETUDIANT));
        String admin = connexion("admin-it", "Admin#2026");

        String filiereId = lire(appel(post("/api/filieres"), admin,
                "{\"code\":\"GLIT\",\"libelle\":\"Génie Logiciel\"}")
                .andExpect(status().isCreated()), "$.id");
        String coursId = lire(appel(post("/api/cours"), admin,
                "{\"code\":\"WEB-IT\",\"intitule\":\"Web\",\"credits\":6}")
                .andExpect(status().isCreated()), "$.id");
        String etuId = lire(appel(post("/api/etudiants"), admin,
                "{\"matricule\":\"GL-IT-001\",\"nom\":\"Diallo\",\"prenom\":\"Moussa\","
                + "\"email\":\"moussa.it@supdeco.sn\",\"dateNaissance\":\"2002-03-14\","
                + "\"filiereId\":" + filiereId + "}")
                .andExpect(status().isCreated()), "$.id");

        String inscription = "{\"etudiantId\":" + etuId + ",\"coursId\":" + coursId
                + ",\"anneeUniversitaire\":\"2026-2027\"}";
        String inscId = lire(appel(post("/api/inscriptions"), admin, inscription)
                .andExpect(status().isCreated()), "$.id");
        appel(post("/api/inscriptions"), admin, inscription).andExpect(status().isConflict());

        appel(patch("/api/inscriptions/" + inscId + "/note"), admin, "{\"note\":16}")
                .andExpect(status().isOk());

        String etudiant = connexion("GL-IT-001", "Etu#2026");
        ResultActions releve = appel(get("/api/me/releve"), etudiant, null)
                .andExpect(status().isOk());
        assertThat(Double.parseDouble(lire(releve, "$.moyenne"))).isEqualTo(16.0);

        appel(get("/api/etudiants"), etudiant, null).andExpect(status().isForbidden());
        appel(get("/api/cours"), null, null).andExpect(status().isUnauthorized());
    }
}
