package sn.supdeco.academieapi.controller;


import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import sn.supdeco.academieapi.dto.InscriptionRequest;
import sn.supdeco.academieapi.dto.InscriptionResponse;
import sn.supdeco.academieapi.dto.NoteRequest;
import sn.supdeco.academieapi.service.InscriptionService;

import java.net.URI;

@RestController
@RequestMapping("/api/inscriptions")
@Validated
public class InscriptionController {

    final private InscriptionService service;

    public InscriptionController(InscriptionService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<InscriptionResponse> inscrire(
            @Valid @RequestBody InscriptionRequest req) {
        InscriptionResponse cree = service.inscrire(req);
        return ResponseEntity.created(URI.create("/api/inscriptions/" + cree.id())).body(cree);
    }

    @PatchMapping("/{id}/note")
    public InscriptionResponse saisirNote(@PathVariable Long id,
                                          @Valid @RequestBody NoteRequest req) {
        return service.saisirNote(id, req);
    }
}
