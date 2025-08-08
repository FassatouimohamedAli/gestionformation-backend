package com.example.gestionformation.controllers;

import com.example.gestionformation.dto.Candidat.CandidatRequest;
import com.example.gestionformation.dto.Candidat.CandidatResponse;
import com.example.gestionformation.dto.Formateur.FormateurRequest;
import com.example.gestionformation.dto.Formateur.FormateurResponse;
import com.example.gestionformation.entity.Candidat;
import com.example.gestionformation.entity.Formateur;
import com.example.gestionformation.file.FileStorageService;
import com.example.gestionformation.service.UserService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

import static org.springframework.http.HttpStatus.CREATED;

@RestController
@CrossOrigin(origins = "http://localhost:3000")
//@RequestMapping("/api/formateurs")
public class UserController {
    @Autowired
    private UserService userService;
    @Autowired
    private FileStorageService fileStorageService; ;

/*
    //Candidat  register
    @PostMapping("/registerCandidat")
    public ResponseEntity<?> AjouterAdmin(@RequestBody Candidat candidat) {
        if (candidat == null) {
            return ResponseEntity.badRequest().body("candidat not found ");
        }
        userService.saveCandidat(candidat);
        return ResponseEntity.ok("Candidat added successfully");
    }
    */

    @PostMapping(value = "/registerCandidat" ,consumes = MediaType.MULTIPART_FORM_DATA_VALUE )
    public ResponseEntity<CandidatResponse> createCandidate(
            @RequestPart("candidat") String candidatJson,
            @RequestPart("image") MultipartFile image) throws JsonProcessingException {

        ObjectMapper objectMapper = new ObjectMapper();
        CandidatRequest candidatRequest = objectMapper.readValue(candidatJson, CandidatRequest.class);
        candidatRequest = new CandidatRequest(
                candidatRequest.nom(),
                candidatRequest.prenom(),
                candidatRequest.cin(),
                candidatRequest.email(),
                candidatRequest.password(),
                image
        );
        return ResponseEntity.status(CREATED).body(userService.saveCandidat(candidatRequest));
    }

    //formateur  register
    /*
    @PostMapping("/registerFormateur")
    public ResponseEntity<?> AjouterAdmin(@RequestBody Formateur formateur) {
        if (formateur == null) {
            return ResponseEntity.badRequest().body("formateur not found ");
        }
        userService.saveFormateur(formateur);
        return ResponseEntity.ok("formateur added successfully");
    }
    */

    @PostMapping(value = "/registerFormateur" ,consumes = MediaType.MULTIPART_FORM_DATA_VALUE )
    public ResponseEntity<FormateurResponse> createFormateur(
            @RequestPart("formateur") String formateurJson,
            @RequestPart("image") MultipartFile image,
            @RequestPart("cv") MultipartFile cv ) throws JsonProcessingException {


//        if (photo == null || photo.isEmpty()) {
//            System.out.println("Image is null or empty");
//        } else {
//            System.out.println("Received image: " + photo.getOriginalFilename());
//        }
//
//        if (cv == null || cv.isEmpty()) {
//            System.out.println("CV is null or empty");
//        } else {
//            System.out.println("Received CV: " + cv.getOriginalFilename());
//        }


        ObjectMapper objectMapper = new ObjectMapper();
        FormateurRequest formateurRequest = objectMapper.readValue(formateurJson, FormateurRequest.class);
        formateurRequest = new FormateurRequest(
                formateurRequest.nom(),
                formateurRequest.prenom(),
                formateurRequest.cin(),
                formateurRequest.email(),
                formateurRequest.password(),
                image,
                formateurRequest.numeroTel(),
                cv,
                formateurRequest.specialites()

        );
        return ResponseEntity.status(CREATED).body(userService.saveFormateur(formateurRequest));
    }


    //candidats  get all
    @GetMapping("/admin/candidats")
    public List<Candidat> getAllCondidats() {
        try {

            return userService.getAllCandidat();
        } catch (Exception e) {

            e.printStackTrace();

            return new ArrayList<>();
        }
    }

    //formateur  get all
    @GetMapping("/admin/formateurs")
    public List<Formateur> getAllFormateur() {
        try {

            return userService.GetAllFormateur();
        } catch (Exception e) {

            e.printStackTrace();

            return new ArrayList<>();
        }
    }

    @GetMapping("/admin/candidat/{id}")
    public CandidatResponse  getcandidat(@PathVariable Long id ) {
        try {

            return userService.GetCadidatById(id);
        } catch (Exception e) {

            e.printStackTrace();

            return null;
        }
    }



    @GetMapping("/admin/formateur/{id}")
    public Formateur  getFormateur(@PathVariable Long id ) {
        try {

            return userService.GetFormateurById(id);
        } catch (Exception e) {

            e.printStackTrace();

            return null;
        }
    }



    //formateur update
    @PatchMapping(value = "/admin/updateFormateur/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> updateFormateur(
            @PathVariable Long id,
            @RequestPart(value = "formateur" , required = false) String formateurJson,
            @RequestPart(value = "image", required = false) MultipartFile image,
            @RequestPart(value = "cv", required = false) MultipartFile cv) throws JsonProcessingException {

        ObjectMapper objectMapper = new ObjectMapper();
        FormateurRequest formateurRequest = objectMapper.readValue(formateurJson, FormateurRequest.class);
        formateurRequest = new FormateurRequest(
                formateurRequest.nom(),
                formateurRequest.prenom(),
                formateurRequest.cin(),
                formateurRequest.email(),
                formateurRequest.password(),
                image,
                formateurRequest.numeroTel(),
                cv,
                formateurRequest.specialites()

        );
        try{
            userService.updateUserForamteur(id , formateurRequest);
            return ResponseEntity.status(HttpStatus.OK).body("Formateur updated successfully.");
        }catch(IllegalArgumentException e){
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Formateur with ID " + id + " not found.");
        } catch (Exception e) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An error occurred while updating the Formateur.");
    }



    }


//candidat update
    @PatchMapping(value = "/admin/updateCandidat/{id}" ,consumes = MediaType.MULTIPART_FORM_DATA_VALUE )
    public ResponseEntity<?> updateCandidat(
            @PathVariable long id ,
            @RequestPart( "candidat" ) String candidatJson,
            @RequestPart(value = "image", required = false) MultipartFile image) throws JsonProcessingException {

        ObjectMapper objectMapper = new ObjectMapper();
        CandidatRequest candidatRequest = objectMapper.readValue(candidatJson, CandidatRequest.class);
        candidatRequest = new CandidatRequest(
                candidatRequest.nom(),
                candidatRequest.prenom(),
                candidatRequest.email(),
                candidatRequest.cin(),
                candidatRequest.password(),
                image
        );

        try {
            userService.updateUserCandidat(id, candidatRequest);
            return ResponseEntity.status(HttpStatus.OK).body("Candidat updated successfully.");
        } catch (IllegalArgumentException e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Candidat with ID " + id + " not found.");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An error occurred while updating the candidat.");
        }
    }




    @DeleteMapping("/admin/deleteformateur/{id}")
    public ResponseEntity<?> deleteFormateur(@PathVariable Long id) {
        try {
            userService.DeleteUser(id);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }




}


