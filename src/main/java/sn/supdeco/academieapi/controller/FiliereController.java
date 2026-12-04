package sn.supdeco.academieapi.controller;


import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import sn.supdeco.academieapi.dto.FiliereRequest;
import sn.supdeco.academieapi.dto.FiliereResponse;
import sn.supdeco.academieapi.service.FiliereService;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/filieres")
@Validated
public class FiliereController {
    final private FiliereService service;


    public FiliereController(FiliereService service) {
        this.service = service;
    }

    // Lister les filieres
    @GetMapping
    public List<FiliereResponse> lister(){
        return service.lister();
    }

     // Recherche filiere
    @GetMapping("/{id}")
    public FiliereResponse trouver(@PathVariable @Positive Long id) {
        return service.trouver(id);
    }

    // Creation d'une filiere
    @Operation(summary = "Crée une filiere")
    @ApiResponse(responseCode = "201", description = "Filiere créé")
    @ApiResponse(responseCode = "409", description = "Code de filiere déjà utilisé")
    @PostMapping
    public ResponseEntity<FiliereResponse> creer(@Valid @RequestBody FiliereRequest req) {
        FiliereResponse cree = service.creer(req);
        return ResponseEntity.created(URI.create("/api/filieres/"+cree.id())).body(cree);
    }

    @PutMapping("/{id}")
    public FiliereResponse modifier(@PathVariable @Positive Long id,
                                  @Valid @RequestBody FiliereRequest req) {
        return service.modifier(id, req);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        service.supprimer(id);
        return ResponseEntity.noContent().build();
    }


}
