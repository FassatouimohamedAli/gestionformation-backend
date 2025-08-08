package com.example.gestionformation.dto.Candidat;

import com.example.gestionformation.entity.Candidat;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import static com.example.gestionformation.entity.Role.CANDIDATE;

@Service
@RequiredArgsConstructor
public class CandidatMapper {

    @Autowired
    private  PasswordEncoder passwordEncoder;

    public CandidatResponse toResponse(Candidat candidat) {
        return new CandidatResponse(
                candidat.getId(),
                candidat.getNom(),
                candidat.getPrenom(),
                candidat.getEmail(),
                candidat.getCin(),
                candidat.getImage()
        );
    }

    public Candidat toCandidate(CandidatRequest candidateRequest) {
        return Candidat.builder()
                .nom(candidateRequest.nom())
                .prenom(candidateRequest.prenom())
                .cin(candidateRequest.cin())
                .email(candidateRequest.email())
                .userPassword(passwordEncoder.encode(candidateRequest.password()))
                .role(CANDIDATE)
                .image(null)
                .build();
    }
}