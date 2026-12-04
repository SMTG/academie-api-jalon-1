package sn.supdeco.academieapi.service;



import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import sn.supdeco.academieapi.dto.EtudiantRequest;
import sn.supdeco.academieapi.dto.EtudiantResponse;
import sn.supdeco.academieapi.entity.Etudiant;
import sn.supdeco.academieapi.entity.Filiere;
import sn.supdeco.academieapi.exception.ConflictException;
import sn.supdeco.academieapi.exception.ResourceNotFoundException;
import sn.supdeco.academieapi.repository.EtudiantRepository;
import org.springframework.transaction.annotation.Transactional;
import sn.supdeco.academieapi.repository.FiliereRepository;
import sn.supdeco.academieapi.repository.InscriptionRepository;

@Service
@Transactional(readOnly=true)
public class EtudiantService {

    final private EtudiantRepository etudiantRepository;
    final private FiliereRepository filiereRepository;
    final  private InscriptionRepository inscriptionRepository;

    public EtudiantService(EtudiantRepository etudiantRepository, FiliereRepository filiereRepository, InscriptionRepository inscriptionRepository) {
        this.etudiantRepository = etudiantRepository;
        this.filiereRepository = filiereRepository;
        this.inscriptionRepository = inscriptionRepository;
    }


    public Page<EtudiantResponse> lister(String filiereCode, Pageable pageable) {
        Page<Etudiant> page = (filiereCode == null)
                ? etudiantRepository.findAll(pageable)
                : etudiantRepository.findByFiliereCode(filiereCode, pageable);
        return page.map(EtudiantResponse::from); // dans la transaction
    }


    private Etudiant charger(Long id) {
        return etudiantRepository.findWithFiliereById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Étudiant", id));
    }

    private void appliquer(Etudiant e, EtudiantRequest req) {
        Filiere filiere = filiereRepository.findById(req.filiereId()).orElseThrow(
                () -> new ResourceNotFoundException("Filière", req.filiereId()));
        e.setMatricule(req.matricule());
        e.setNom(req.nom());
        e.setPrenom(req.prenom());
        e.setEmail(req.email());
        e.setDateNaissance(req.dateNaissance());
        e.setFiliere(filiere);
    }
    // Recherche
    public EtudiantResponse trouver(Long id) {
        return EtudiantResponse.from(charger(id));
    }

    @Transactional
    public EtudiantResponse creer(EtudiantRequest req) {
        if (etudiantRepository.existsByMatricule(req.matricule())) {
            throw new ConflictException("Matricule déjà utilisé : " + req.matricule());
        }
        if (etudiantRepository.existsByEmail(req.email())) {
            throw new ConflictException("E-mail déjà utilisé : " + req.email());
        }
        Etudiant e = new Etudiant();
        appliquer(e, req);
        return EtudiantResponse.from(etudiantRepository.save(e));
    }

    @Transactional
    public EtudiantResponse modifier(Long id, EtudiantRequest req) {
        Etudiant e = charger(id);
        if (etudiantRepository.existsByMatriculeAndIdNot(req.matricule(), id)) {
            throw new ConflictException("Matricule déjà utilisé : " + req.matricule());
        }
        if (etudiantRepository.existsByEmailAndIdNot(req.email(), id)) {
            throw new ConflictException("E-mail déjà utilisé : " + req.email());
        }
        appliquer(e, req);
        return EtudiantResponse.from(e);                 // dirty checking
    }

    @Transactional
    public void supprimer(Long id) {
        charger(id);
        if (inscriptionRepository.existsByEtudiantId(id)) {
            throw new ConflictException("Cet étudiant a des inscriptions : suppression impossible");
        }
        etudiantRepository.deleteById(id);
    }

}
