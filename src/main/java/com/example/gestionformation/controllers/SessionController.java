package com.example.gestionformation.controllers;


import com.example.gestionformation.dto.Candidat.CandidatRequest;

import com.example.gestionformation.dto.session.SessionReponse;
import com.example.gestionformation.dto.session.SessionRequest;
import com.example.gestionformation.entity.Session;
import com.example.gestionformation.exceptions.CandidatSessionException;
import com.example.gestionformation.service.SessionService;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@CrossOrigin(origins = "http://localhost:3000")
public class SessionController {

    @Autowired
    private SessionService sessionService;




    @PostMapping(value = "/admin/createSession" ,  consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<SessionReponse> createSession(
            @RequestPart("session") String sessionJson,
            @RequestPart("planning") MultipartFile planning ) throws JsonProcessingException {
        ObjectMapper objectMapper = new ObjectMapper();
        SessionRequest sessionRequest = objectMapper.readValue(sessionJson, SessionRequest.class);
        sessionRequest = new SessionRequest(
                sessionRequest.dateDebut(),
                sessionRequest.dateFin(),
                planning,
                sessionRequest.formationId(),
                sessionRequest.formateurIds(),
                sessionRequest.candidatIds()
        );
        SessionReponse sessionReponse = sessionService.saveSession(sessionRequest);
        return new ResponseEntity<>(sessionReponse, HttpStatus.CREATED);
    }



    @PatchMapping(value = "/inscrireCandidat/{id}" ,consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<SessionReponse> inscrireCandidat(
            @PathVariable Long id,
            @RequestPart("candidatInscrire") String candidatInscrireJson,
            @RequestPart("image") MultipartFile image) throws JsonProcessingException {

            try {
                ObjectMapper objectMapper = new ObjectMapper();
                CandidatRequest candidatRequest = objectMapper.readValue(candidatInscrireJson, CandidatRequest.class);
                candidatRequest = new CandidatRequest(
                        candidatRequest.nom(),
                        candidatRequest.prenom(),
                        candidatRequest.cin(),
                        candidatRequest.email(),
                        candidatRequest.password(),
                        image
                );


                SessionReponse response = sessionService.inscrireCandidatSession(id, candidatRequest);
                return ResponseEntity.ok(response);

            } catch (JsonProcessingException  e) {
                throw new RuntimeException("Error in inscriting candidat");

            } catch (RuntimeException e) {
                throw new RuntimeException(e);
            }

        }
    @GetMapping("/candidat/candidatsessions")
    public String  bonjour(){
        return "Bonjour candiat" ;
    }




    @GetMapping("/candidat/sessions")
    public ResponseEntity<?> getMySessions(@RequestHeader("Authorization") String tokenAuth) {
        // Vérifier que le token est présent et valide
        if (tokenAuth == null || !tokenAuth.startsWith("Bearer ")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Token JWT manquant ou invalide.");
        }

        try {

            String token = tokenAuth.substring(7);
            System.out.println(token);

            List<Session> sessionsCandidat = sessionService.getSessionsCandidat(token);
            return ResponseEntity.ok(sessionsCandidat);

        } catch (CandidatSessionException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Candidat non trouvé : " + e.getMessage());
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Accès interdit : " + e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Erreur lors de la récupération des sessions : " + e.getMessage());
        }
    }

    @GetMapping("/formateur/sessions")
    public ResponseEntity<?> getMySessionsforamteur(@RequestHeader("Authorization") String tokenAuth) {
        // Vérifier que le token est présent et valide
        if (tokenAuth == null || !tokenAuth.startsWith("Bearer ")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Token JWT manquant ou invalide.");
        }

        try {
            // Extraire le token à partir du header Authorization
            String token = tokenAuth.substring(7);
            System.out.println(token);
            // Appel au service pour récupérer les sessions du candidat
            List<Session> sessionsCandidat = sessionService.getSessionsformateur(token);
            return ResponseEntity.ok(sessionsCandidat);

        } catch (CandidatSessionException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("foramteur non trouvé : " + e.getMessage());
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Accès foramteur : " + e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Erreur lors de la récupération des sessions : " + e.getMessage());
        }
    }


    @GetMapping("/getSessionByforamtion/{id}")
    public ResponseEntity<?> getSessionByforamtion(@PathVariable Long id) {

        try {
            return ResponseEntity.ok(sessionService.getSessionByFormation(id));
        }catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Erreur lors de la récupération des sessions : " + e.getMessage());
        }
    }

    @GetMapping("/candidat/checkCandidatInscription/{sessionId}")
    public ResponseEntity<?> checkCandidatInscription(@PathVariable Long sessionId, @RequestHeader("Authorization") String tokenAuth) {
        try{
            String token = tokenAuth.substring(7);

            boolean isInscrit = sessionService.isCandidatInscrit(sessionId, token);
            return ResponseEntity.ok(isInscrit);
        }catch(RuntimeException e){
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Accès candidat : " + e.getMessage());
        }



    }



    @GetMapping("/sessions/downloadplanning/{id}")
    public ResponseEntity<Resource> downloadplanning(@PathVariable Long  id) {
        try {
            // Appel au service pour récupérer le fichier
            Resource resource = sessionService.downloadprogramme(id);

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


    @GetMapping("/admin/getallsessions")
public ResponseEntity<List<Session>> getAllSessions(){
    return ResponseEntity.ok(sessionService.getallSession());
}


    @DeleteMapping("/admin/deletesession/{id}")
    public ResponseEntity<?> deleteSession(@PathVariable Long id) {
        try {
           sessionService.deleteSession(id);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }


    @PatchMapping(value = "/admin/udaptedsession/{id}" , consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<SessionReponse> updateSession(
            @PathVariable Long id ,
            @RequestPart("session") String sessionJson,
            @RequestPart(value = "planning", required = false) MultipartFile planning) throws JsonProcessingException {

        ObjectMapper objectMapper = new ObjectMapper();
        SessionRequest sessionRequest = objectMapper.readValue(sessionJson, SessionRequest.class);
        sessionRequest = new SessionRequest(
                sessionRequest.dateDebut(),
                sessionRequest.dateFin(),
                planning,
                sessionRequest.formationId(),
                sessionRequest.formateurIds(),
                sessionRequest.candidatIds()
                );
        return ResponseEntity.ok(sessionService.updateSession(id, sessionRequest));
    }





    }


