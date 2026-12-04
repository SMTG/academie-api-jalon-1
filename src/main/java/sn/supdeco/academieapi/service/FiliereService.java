package sn.supdeco.academieapi.service;


import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import sn.supdeco.academieapi.dto.CoursRequest;
import sn.supdeco.academieapi.dto.CoursResponse;
import sn.supdeco.academieapi.dto.FiliereRequest;
import sn.supdeco.academieapi.dto.FiliereResponse;
import sn.supdeco.academieapi.entity.Cours;
import sn.supdeco.academieapi.entity.Filiere;
import sn.supdeco.academieapi.exception.ConflictException;
import sn.supdeco.academieapi.exception.ResourceNotFoundException;
import sn.supdeco.academieapi.repository.FiliereRepository;

import java.util.List;


@Service
@Transactional(readOnly = true)
public class FiliereService {

    final private FiliereRepository filiereRepository;

    public FiliereService(FiliereRepository filiereRepository) {
        this.filiereRepository = filiereRepository;
    }

    public List<FiliereResponse> lister() {
        return filiereRepository.findAll().stream().map(FiliereResponse::from).toList();
    }

    // Charger une filiere
    private Filiere charger(Long id) {
        return filiereRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Filiere", id));
    }
    // Appliquer une filiere
    private void appliquer(Filiere filiere, FiliereRequest req) {
        filiere.setCode(req.code());
        filiere.setLibelle(req.libelle());
    }

    public FiliereResponse trouver(Long id) {
        return FiliereResponse.from(charger(id));
    }


    public FiliereResponse creer(FiliereRequest req) {
        if (filiereRepository.existsByCode(req.code())) {
            throw new ConflictException("Le code de la filiere existe déjà : " + req.code());
        }
        Filiere filiere = new Filiere();
        appliquer(filiere, req);
        return FiliereResponse.from(filiereRepository.save(filiere));
    }

    public FiliereResponse modifier(Long id, FiliereRequest req) {
        Filiere filiere = charger(id);
        // verification code filiere
        if (filiereRepository.existsByCode(req.code())) {
            throw new ConflictException("Le code " + req.code() + " est déjà utilisé");
        }
        appliquer(filiere, req);
        return FiliereResponse.from(filiereRepository.save(filiere));
    }

    public void supprimer(Long id) {
        charger(id); // lève 404 si l'id n'existe pas
        filiereRepository.deleteById(id);
    }


}
