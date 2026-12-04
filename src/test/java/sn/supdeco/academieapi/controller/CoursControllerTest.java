package sn.supdeco.academieapi.controller;

import static org.hamcrest.Matchers.endsWith;                 // Hamcrest (et non Mockito)
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import sn.supdeco.academieapi.config.SecurityConfig;
import sn.supdeco.academieapi.dto.CoursResponse;
import sn.supdeco.academieapi.exception.ConflictException;
import sn.supdeco.academieapi.exception.GlobalExceptionHandler;
import sn.supdeco.academieapi.service.CoursService;
import sn.supdeco.academieapi.service.UtilisateurDetailsService;

@WebMvcTest(CoursController.class)
@Import({SecurityConfig.class, GlobalExceptionHandler.class})
class CoursControllerTest {

    @Autowired MockMvc mvc;
    @MockitoBean CoursService service;
    @MockitoBean JwtDecoder jwtDecoder;                  // requis par le serveur de ressources
    @MockitoBean UtilisateurDetailsService detailsService; // utilisé par l'AuthenticationManager

    private static RequestPostProcessor role(String role) {
        return jwt().authorities(new SimpleGrantedAuthority("ROLE_" + role));
    }

    private static final String JSON =
            "{\"code\":\"GL-M1-X\",\"intitule\":\"Cours X\",\"credits\":4}";

    @Test
    void sansJetonRenvoie401() throws Exception {
        mvc.perform(get("/api/cours")).andExpect(status().isUnauthorized());
    }

    @Test
    void etudiantPeutLister() throws Exception {
        when(service.lister(any()))
                .thenReturn(List.of(new CoursResponse(1L, "GL-M1-X", "Cours X", 4)));
        mvc.perform(get("/api/cours").with(role("ETUDIANT")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].code").value("GL-M1-X"));
    }

    @Test
    void etudiantNePeutPasCreer() throws Exception {
        mvc.perform(post("/api/cours").with(role("ETUDIANT"))
                        .contentType(MediaType.APPLICATION_JSON).content(JSON))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminCreeEtRecoit201AvecLocation() throws Exception {
        when(service.creer(any())).thenReturn(new CoursResponse(7L, "GL-M1-X", "Cours X", 4));
        mvc.perform(post("/api/cours").with(role("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON).content(JSON))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/api/cours/7")));
    }

    @Test
    void validationInvalideRenvoie400AvecErreurs() throws Exception {
        mvc.perform(post("/api/cours").with(role("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"code\":\"\",\"intitule\":\"\",\"credits\":0}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erreurs").exists());
    }

    @Test
    void doublonRenvoie409() throws Exception {
        when(service.creer(any())).thenThrow(new ConflictException("Le code existe déjà"));
        mvc.perform(post("/api/cours").with(role("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON).content(JSON))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Le code existe déjà"));
    }
}