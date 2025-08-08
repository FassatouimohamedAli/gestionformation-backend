package com.example.gestionformation.controllers;

import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import com.example.gestionformation.dto.Formation.FormationRequest;
import com.example.gestionformation.dto.Formation.FormationResponse;
import com.example.gestionformation.entity.Formation;
import com.example.gestionformation.service.FormationService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Collections;
import java.util.List;

import static org.springframework.http.HttpStatus.CREATED;
@CrossOrigin(origins = "http://localhost:3000")
@RestController
public class FormationController {

    @Autowired
    private FormationService formationService;


    @PostMapping(value = "/admin/saveFormation" ,consumes = MediaType.MULTIPART_FORM_DATA_VALUE )
    public ResponseEntity<FormationResponse> createCandidate(
            @RequestPart("formation") String formationJson,
            @RequestPart("programme") MultipartFile programme) throws JsonProcessingException {
//System.out.println("aaaaaaaaaaaaaaaaaa");
        ObjectMapper objectMapper = new ObjectMapper();
        FormationRequest formationRequest = objectMapper.readValue(formationJson, FormationRequest.class);
        formationRequest = new FormationRequest(
                formationRequest.titre(),
                formationRequest.description(),
                formationRequest.chargeHoraire(),
                programme,
                formationRequest.niveau(),
                formationRequest.tags()
        );
        //System.out.println("bbbbbb");
        return ResponseEntity.status(CREATED).body(formationService.createFormation(formationRequest));
    }

    @GetMapping("/formations")
    public ResponseEntity<List<Formation>> getAllFormations() {
        return ResponseEntity.ok(formationService.getAllFormations());
    }

    @GetMapping("/formations/{id}")
    public ResponseEntity<Formation> getFormation(@PathVariable  long id ) {
        return ResponseEntity.ok(formationService.getFormationById(id));
    }

    @GetMapping("/formations/formationtitre")
    public ResponseEntity<List<Formation>> getAllFormationsBytitre(@RequestParam  String titre){
        return ResponseEntity.ok(formationService.getFormationByTitre(titre));
    }


    // Mettre à jour une formation
    @PatchMapping(value = "/admin/udaptedFormation/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE )
    public ResponseEntity<FormationResponse> updateFormation(
            @PathVariable Long id,
            @RequestPart("formation") String formationJson,
            @RequestPart(value = "programme", required = false) MultipartFile programme) throws JsonProcessingException {
        ObjectMapper objectMapper = new ObjectMapper();
        FormationRequest formationRequest = objectMapper.readValue(formationJson, FormationRequest.class);
        formationRequest = new FormationRequest(
                formationRequest.titre(),
                formationRequest.description(),
                formationRequest.chargeHoraire(),
                programme,
                formationRequest.niveau(),
                formationRequest.tags()
        );
        return ResponseEntity.ok(formationService.updateFormation(id, formationRequest));
    }


    @DeleteMapping("/admin/formation/{id}")
    public ResponseEntity<Void> deleteFormation(@PathVariable Long id) {
        formationService.deleteFormation(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/formations/tags")
    public ResponseEntity<List<String>> getAllTags() {
        try {
            List<String> tags = formationService.getAllTags();
            return ResponseEntity.ok(tags);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Collections.emptyList());
        }
    }


    @GetMapping("/formationsByTag")
    public ResponseEntity<List<FormationResponse>> getFormationsByTag(@RequestParam List<String> tag) {
        try {
            System.out.println(tag);
            List<FormationResponse> formations = formationService.filterFormationsByTags(tag);
            return ResponseEntity.ok(formations);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Collections.emptyList());
        }
    }


    @GetMapping("/formations/downloadprogramme/{id}")
    public ResponseEntity<Resource> downloadProgramme(@PathVariable Long  id) {
        try {
            // Appel au service pour récupérer le fichier
            Resource resource = formationService.downloadProgramme(id);

            // Préparer l'en-tête pour le téléchargement
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + resource.getFilename() + "\"")
                    .body(resource);
        } catch (Exception e) {
            // Gérer les erreurs si le fichier n'est pas trouvé ou une autre exception survient
            return ResponseEntity.status(404)
                    .header(HttpHeaders.CONTENT_TYPE, "text/plain")
                    .body(null);
        }
    }
}
