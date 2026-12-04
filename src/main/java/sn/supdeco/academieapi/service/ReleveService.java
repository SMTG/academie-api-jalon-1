package sn.supdeco.academieapi.service;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import sn.supdeco.academieapi.dto.ReleveResponse;
import sn.supdeco.academieapi.entity.Etudiant;
import sn.supdeco.academieapi.entity.Inscription;
import sn.supdeco.academieapi.exception.ResourceNotFoundException;
import sn.supdeco.academieapi.repository.EtudiantRepository;
import sn.supdeco.academieapi.repository.InscriptionRepository;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ReleveService {

    private final EtudiantRepository etudiants;
    private final InscriptionRepository inscriptions;

    public ReleveService(EtudiantRepository etudiants, InscriptionRepository inscriptions) {
        this.etudiants = etudiants;
        this.inscriptions = inscriptions;
    }

    public ReleveResponse pourId(Long id) {
        Etudiant e = etudiants.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Étudiant", id));
        return construire(e);
    }

    public ReleveResponse pourMatricule(String matricule) {
        Etudiant e = etudiants.findByMatricule(matricule)
                .orElseThrow(() -> new ResourceNotFoundException("Étudiant", matricule));
        return construire(e);
    }

    private ReleveResponse construire(Etudiant e) {
        List<Inscription> liste = inscriptions.findDetailleesParEtudiant(e.getId());

        List<ReleveResponse.LigneReleve> lignes = liste.stream()
                .map(i -> new ReleveResponse.LigneReleve(
                        i.getCours().getCode(), i.getCours().getIntitule(),
                        i.getCours().getCredits(), i.getAnneeUniversitaire(), i.getNote()))
                .toList();

        return new ReleveResponse(e.getMatricule(), e.getNom(), e.getPrenom(), lignes,
                CalculMoyenne.ponderee(liste).orElse(null));
    }

}