package sn.supdeco.academieapi.service;


import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import sn.supdeco.academieapi.dto.InscriptionRequest;
import sn.supdeco.academieapi.dto.InscriptionResponse;
import sn.supdeco.academieapi.dto.NoteRequest;
import sn.supdeco.academieapi.entity.Cours;
import sn.supdeco.academieapi.entity.Etudiant;
import sn.supdeco.academieapi.entity.Inscription;
import sn.supdeco.academieapi.exception.ConflictException;
import sn.supdeco.academieapi.exception.ResourceNotFoundException;
import sn.supdeco.academieapi.repository.CoursRepository;
import sn.supdeco.academieapi.repository.EtudiantRepository;
import sn.supdeco.academieapi.repository.InscriptionRepository;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class InscriptionService {

    private final InscriptionRepository inscriptions;
    private final EtudiantRepository etudiants;
    private final CoursRepository cours;
    private final Notificateur notificateur;

    public InscriptionService(InscriptionRepository inscriptions, EtudiantRepository etudiants, CoursRepository cours, Notificateur notificateur) {
        this.inscriptions = inscriptions;
        this.etudiants = etudiants;
        this.cours = cours;
        this.notificateur = notificateur;
    }

    public List<InscriptionResponse> listerParEtudiant(Long etudiantId) {
        if (!etudiants.existsById(etudiantId)) {
            throw new ResourceNotFoundException("Étudiant", etudiantId);
        }
        return inscriptions.findDetailleesParEtudiant(etudiantId).stream()
                .map(InscriptionResponse::from).toList();
    }
    @Transactional
    public InscriptionResponse inscrire(InscriptionRequest req) {
        Etudiant etudiant = etudiants.findById(req.etudiantId()).orElseThrow(
                () -> new ResourceNotFoundException("Étudiant", req.etudiantId()));
        Cours c = cours.findById(req.coursId()).orElseThrow(
                () -> new ResourceNotFoundException("Cours", req.coursId()));
        if (inscriptions.existsByEtudiantIdAndCoursIdAndAnneeUniversitaire(
                etudiant.getId(), c.getId(), req.anneeUniversitaire())) {
            throw new ConflictException("Étudiant déjà inscrit à ce cours cette année");
        }
        Inscription saved = inscriptions.save(
                new Inscription(etudiant, c, req.anneeUniversitaire()));
        notificateur.envoyer(etudiant.getEmail(),
                "Inscription confirmée : " + c.getIntitule());
        return InscriptionResponse.from(saved);
    }

    @Transactional
    public InscriptionResponse saisirNote(Long id, NoteRequest req) {
        Inscription i = inscriptions.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("Inscription", id));
        i.setNote(req.note()); // dirty checking : pas de save()
        return InscriptionResponse.from(i);
    }


}
