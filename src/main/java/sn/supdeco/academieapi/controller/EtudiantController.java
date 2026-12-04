package sn.supdeco.academieapi.controller;


import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import sn.supdeco.academieapi.dto.*;
import sn.supdeco.academieapi.service.EtudiantService;
import sn.supdeco.academieapi.service.InscriptionService;
import sn.supdeco.academieapi.service.ReleveService;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/etudiants")
@Validated
public class EtudiantController {

    final private EtudiantService service;
    final private InscriptionService inscriptions;
    final private  ReleveService releveService;

    public EtudiantController(EtudiantService service, InscriptionService inscriptions, ReleveService releveService) {
        this.service = service;
        this.inscriptions = inscriptions;
        this.releveService = releveService;
    }


    @GetMapping
     public Page<EtudiantResponse> lister(@RequestParam(required = false) String filiereCode, Pageable pageable) {
       return service.lister(filiereCode, pageable);
   }

    @GetMapping("/{id}")
    public EtudiantResponse trouver(@PathVariable @Positive Long id) {
        return service.trouver(id);
    }

    public List<InscriptionResponse>inscriptions(@PathVariable Long id){
        return inscriptions.listerParEtudiant(id);
    }
    // Creation d'une etudiant
    @Operation(summary = "Crée un etudiant")
    @ApiResponse(responseCode = "201", description = "Etudiant créé")
    @PostMapping
    public ResponseEntity<EtudiantResponse> creer(@Valid @RequestBody EtudiantRequest req) {
        EtudiantResponse cree = service.creer(req);
        return ResponseEntity.created(URI.create("/api/etudiants/"+cree.id())).body(cree);
    }

    @PutMapping("/{id}")
    public EtudiantResponse modifier(@PathVariable  Long id,
                                    @Valid @RequestBody EtudiantRequest req) {
        return service.modifier(id, req);
    }
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT) // 204
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {

        service.supprimer(id);
        return ResponseEntity.noContent().build();
    }

// Pour releve
@GetMapping("/{id}/releve")
public ReleveResponse releve(@PathVariable @Positive Long id) {
    return releveService.pourId(id);
}

}
