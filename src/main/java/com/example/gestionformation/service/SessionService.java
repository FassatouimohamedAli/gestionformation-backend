package com.example.gestionformation.service;

import com.example.gestionformation.dto.Candidat.CandidatMapper;
import com.example.gestionformation.dto.Candidat.CandidatRequest;
import com.example.gestionformation.dto.Candidat.CandidatResponse;
import com.example.gestionformation.dto.session.SessionMapper;
import com.example.gestionformation.dto.session.SessionReponse;
import com.example.gestionformation.dto.session.SessionRequest;
import com.example.gestionformation.entity.Candidat;
import com.example.gestionformation.entity.Formateur;
import com.example.gestionformation.entity.Formation;
import com.example.gestionformation.entity.Session;
import com.example.gestionformation.exceptions.CandidatRegistreException;
import com.example.gestionformation.exceptions.CandidatSessionException;
import com.example.gestionformation.exceptions.FormateurSessionException;
import com.example.gestionformation.file.FileStorageService;
import com.example.gestionformation.repository.CandidatRepo;
import com.example.gestionformation.repository.FormateurRepo;
import com.example.gestionformation.repository.FormationRepo;
import com.example.gestionformation.repository.SessionRepo;
import com.example.gestionformation.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class SessionService {

    @Autowired
    private SessionRepo sessionRepo;

    @Autowired
    private SessionMapper sessionMapper ;
    @Autowired
    private FormateurRepo formateurRepo;

    @Autowired
    private CandidatRepo candidatRepo;

    @Autowired
    private FormationRepo formationRepo;
@Autowired
private FileStorageService fileStorageService;
    @Autowired
    private CandidatMapper candidatMapper;
    @Autowired
    private UserService userService;
@Autowired
    private JwtUtil jwtUtil; ;


    // Create or Update a session
    public SessionReponse saveSession(SessionRequest sessionRequest) {
        if (sessionRequest.formateurIds().size() > 2) {
            throw new FormateurSessionException("Max 2 formateurs per session are allowed");
        }

        if (sessionRequest.candidatIds().size() > 15 ) {
            throw new CandidatSessionException("Max 15 candidat per session are allowed");
        }

        String planningFileName = null;
        if (sessionRequest.planning() != null && !sessionRequest.planning().isEmpty()) {

            planningFileName = fileStorageService.saveFile(sessionRequest.planning());
        }

            Session session = sessionMapper.toSession(sessionRequest);
            session.setPlanning(planningFileName);
            session = sessionRepo.save(session);
            return sessionMapper.toResponse(session);
        }

        //updated session
        public  SessionReponse inscrireCandidatSession(Long idSession , CandidatRequest inscritcandidatRequest) {
            Optional<Session> session = sessionRepo.findById(idSession);
            Candidat ObjectCandidatInscrit = candidatMapper.toCandidate(inscritcandidatRequest);

            if(session.get().getCandidats().size()> 15 ) {
                throw new CandidatSessionException("Max 15 candidat per session are allowed");
            }
            Session sessionExist = session.get();
            if(sessionExist.getCandidats().contains(ObjectCandidatInscrit)) {
                throw new CandidatRegistreException("candidat register ");
            }
           CandidatResponse responseCandiat =  userService.saveCandidat(inscritcandidatRequest);
           Candidat candidatInscrire =  candidatRepo.findById(responseCandiat.id()).get();

            sessionExist.getCandidats().add(candidatInscrire);

            return sessionMapper.toResponse(sessionRepo.save(sessionExist));

            }

            public CandidatResponse candidatLogIn(String  token ) {

        String email = jwtUtil.extractEmail(token);
                Optional<Candidat> candAuth = candidatRepo.findByEmail(email);
                if(candAuth.isPresent()) {
                    throw new CandidatSessionException("Candidat non existant.");
                }

                return candidatMapper.toResponse(candAuth.get());
            }

    public List<Session> getSessionsCandidat(String token) {
        // Extraire l'email utilisateur depuis le token
        String email = jwtUtil.extractEmail(token);
        System.out.println(email);

        // Vérifier si le candidat existe dans la base de données
        Optional<Candidat> candAuth = candidatRepo.findByEmail(email);
        if (!candAuth.isPresent()) {
            throw new CandidatSessionException("Candidat non existant.");
        }


        // Retourner les sessions associées à ce candidat
        return sessionRepo.findByCandidats_Id(candAuth.get().getId());
    }

    public List<Session> getSessionsformateur(String token) {
        // Extraire l'email utilisateur depuis le token
        String email = jwtUtil.extractEmail(token);
        System.out.println(email);

        // Vérifier si le candidat existe dans la base de données
        Optional<Formateur> formateurAuth = formateurRepo.findByEmail(email);
        if (!formateurAuth.isPresent()) {
            throw new CandidatSessionException("formateur non existant.");
        }


        // Retourner les sessions associées à ce candidat
        return sessionRepo.findByFormateurs_Id(formateurAuth.get().getId());
    }

public List<Session> getSessionByFormation(Long formationId){
        Optional<Formation> f = formationRepo.findById(formationId) ;
        if(!f.isPresent()){
            throw new CandidatSessionException("formation non exist.");
        }
        Formation formation  = f.get();


        return sessionRepo.findByFormation_Id(formation.getId());
}


    public boolean isCandidatInscrit(Long sessionId, String token ) {
        String email = jwtUtil.extractEmail(token);
        System.out.println(email);
        Optional<Candidat> candAuth = candidatRepo.findByEmail(email);
        Optional<Session> session = sessionRepo.findById(sessionId);

        if (!candAuth.isPresent()) {
            throw new CandidatSessionException("Candidat non existant.");
        }

        if (session.isPresent()) {
            return session.get().getCandidats().stream()
                    .anyMatch(candidat -> candidat.getId().equals(candAuth.get().getId()));
        }
        return false;
    }


    public Resource downloadprogramme(Long id) {
        Session s = sessionRepo.findById(id).get();
        String planningName = s.getPlanning();
        return fileStorageService.loadFileAsResource(planningName);

    }


    public List<Session> getallSession(){
        return sessionRepo.findAll();
    }

    public void deleteSession(Long idSession) {
        Optional<Session> session = sessionRepo.findById(idSession);
        if(!session.isPresent()){
            throw new CandidatSessionException("Session non exist.");
        }

         sessionRepo.delete(session.get());
    }


    public SessionReponse updateSession(Long id, SessionRequest sessionRequest) {
        Session sessionExist = sessionRepo.findById(id)
                .orElseThrow(() -> new CandidatSessionException("Session non exist."));

        if (sessionRequest.dateDebut() != null) {
            sessionExist.setDateDebut(sessionRequest.dateDebut());
        }

        if (sessionRequest.dateFin() != null) {
            sessionExist.setDateFin(sessionRequest.dateFin());
        }


        if (sessionRequest.planning() != null && !sessionRequest.planning().isEmpty()) {
            if (fileStorageService.isPdfFile(sessionRequest.planning())) {
                String planningFileName = fileStorageService.saveFile(sessionRequest.planning());
                sessionExist.setPlanning(planningFileName);
            } else {
                throw new IllegalArgumentException("Invalid file: Only PDFs are allowed");
            }
        }

        if (sessionRequest.formationId() != null) {
            Formation formation = formationRepo.findById(sessionRequest.formationId())
                    .orElseThrow(() -> new IllegalArgumentException("Formation not found with id: " + sessionRequest.formationId()));
            sessionExist.setFormation(formation);
        }

        if (sessionRequest.formateurIds() != null && !sessionRequest.formateurIds().isEmpty()) {
            List<Formateur> formateurs = new ArrayList<>();
            for (Long formateurId : sessionRequest.formateurIds()) {
                Formateur formateur = formateurRepo.findById(formateurId)
                        .orElseThrow(() -> new IllegalArgumentException("Formateur not found with id: " + formateurId));
                formateurs.add(formateur);
            }
            sessionExist.setFormateurs(formateurs);
        }

        if (sessionRequest.candidatIds() != null && !sessionRequest.candidatIds().isEmpty()) {
            List<Candidat> candidats = new ArrayList<>();
            for (Long candidatId : sessionRequest.candidatIds()) {
                Candidat candidat = candidatRepo.findById(candidatId)
                        .orElseThrow(() -> new IllegalArgumentException("Candidat not found with id: " + candidatId));
                candidats.add(candidat);
            }
            sessionExist.setCandidats(candidats);
        }

        //Session s = sessionMapper.toSession(sessionRequest) ;
        return sessionMapper.toResponse(sessionRepo.save(sessionExist));

    }

}




