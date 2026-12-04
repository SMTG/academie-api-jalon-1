package sn.supdeco.academieapi.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import sn.supdeco.academieapi.dto.InscriptionRequest;
import sn.supdeco.academieapi.entity.Cours;
import sn.supdeco.academieapi.entity.Etudiant;
import sn.supdeco.academieapi.entity.Inscription;
import sn.supdeco.academieapi.exception.ConflictException;
import sn.supdeco.academieapi.exception.ResourceNotFoundException;
import sn.supdeco.academieapi.repository.CoursRepository;
import sn.supdeco.academieapi.repository.EtudiantRepository;
import sn.supdeco.academieapi.repository.InscriptionRepository;

@ExtendWith(MockitoExtension.class)
class InscriptionServiceTest {

    @Mock InscriptionRepository inscriptions;
    @Mock EtudiantRepository etudiants;
    @Mock CoursRepository cours;
    @Mock Notificateur notificateur;
    @InjectMocks InscriptionService service;

    private final InscriptionRequest req = new InscriptionRequest(1L, 2L, "2026-2027");

    @Test
    void inscritEtNotifie() {
        Etudiant e = new Etudiant();
        e.setEmail("a@supdeco.sn");
        Cours c = new Cours();
        c.setIntitule("Web");
        when(etudiants.findById(1L)).thenReturn(Optional.of(e));
        when(cours.findById(2L)).thenReturn(Optional.of(c));
        when(inscriptions.existsByEtudiantIdAndCoursIdAndAnneeUniversitaire(any(), any(), anyString()))
                .thenReturn(false);
        when(inscriptions.save(any(Inscription.class))).thenAnswer(inv -> inv.getArgument(0));

        var res = service.inscrire(req);

        assertThat(res.coursCode()).isEqualTo(c.getCode());
        verify(notificateur).envoyer(anyString(), anyString());
    }

    @Test
    void refuseLaDoubleInscription() {
        when(etudiants.findById(1L)).thenReturn(Optional.of(new Etudiant()));
        when(cours.findById(2L)).thenReturn(Optional.of(new Cours()));
        when(inscriptions.existsByEtudiantIdAndCoursIdAndAnneeUniversitaire(any(), any(), anyString()))
                .thenReturn(true);

        assertThatThrownBy(() -> service.inscrire(req)).isInstanceOf(ConflictException.class);
        verify(inscriptions, never()).save(any());
        verify(notificateur, never()).envoyer(anyString(), anyString());
    }

    @Test
    void etudiantInconnu() {
        when(etudiants.findById(anyLong())).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.inscrire(req))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
