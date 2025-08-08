package com.example.gestionformation.dto.session;

import com.example.gestionformation.entity.Candidat;
import com.example.gestionformation.entity.Formateur;
import com.example.gestionformation.entity.Formation;
import com.example.gestionformation.entity.Session;
import com.example.gestionformation.repository.CandidatRepo;
import com.example.gestionformation.repository.FormateurRepo;
import com.example.gestionformation.repository.FormationRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SessionMapper {

    @Autowired
    private FormationRepo formationRepo ;
    @Autowired
    private FormateurRepo formateurRepo ;
    @Autowired
    private CandidatRepo candidatRepo ;

    public SessionReponse toResponse(Session session ) {
        List<Long> formateurIds = session.getFormateurs().stream()
                .map(Formateur -> Formateur.getId())  // Convert formateurs to IDs
                .toList();


        List<Long> candidatIds = session.getCandidats().stream()
                .map(candidat -> candidat.getId())  // Convert candidats to IDs
                .toList();

        return new SessionReponse(
                session.getId(),
                session.getDateDebut(),
                session.getDateFin(),
                session.getPlanning(),
                session.getFormation().getId(),
                formateurIds,
                candidatIds

        );
    }

    // Map FormationRequest to Formation entity
    public Session toSession(SessionRequest sessionRequest) {
        Formation formation = formationRepo.findById(sessionRequest.formationId())
                .orElseThrow(() -> new IllegalArgumentException("Formation not found with id: " + sessionRequest.formationId()));


        List<Formateur> formateurs = new ArrayList<>() ;

        for ( long formateurIds : sessionRequest.formateurIds()) {
            if ( formateurRepo.findById(formateurIds).isEmpty()){
                throw new IllegalArgumentException("Formateur not found with id: " + formateurIds);
            }

           formateurs.add(formateurRepo.findById(formateurIds).get());
        }

        List<Candidat> candidats = new ArrayList<>() ;
        for ( long candidatIds : sessionRequest.candidatIds()) {
            if ( candidatRepo.findById(candidatIds).isEmpty()){
                throw new IllegalArgumentException("Candidat  not found with id: " + candidatIds);
            }

            candidats.add(candidatRepo.findById(candidatIds).get());
        }


        return Session.builder()
                .dateDebut(sessionRequest.dateDebut())
                .dateFin(sessionRequest.dateFin())
                .planning(null)
                .formation(formation)
                .formateurs(formateurs)
                .candidats(candidats)
                .build();
    }
}
