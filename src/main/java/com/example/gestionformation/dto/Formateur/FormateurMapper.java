package com.example.gestionformation.dto.Formateur;

import com.example.gestionformation.entity.Formateur;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import static com.example.gestionformation.entity.Role.FORMATEUR;

@Service
@RequiredArgsConstructor
public class FormateurMapper {

    @Autowired
    private PasswordEncoder passwordEncoder;

    public FormateurResponse toResponse(Formateur formateur) {
        return new FormateurResponse(
                formateur.getId(),
                formateur.getNom(),
                formateur.getPrenom(),
                formateur.getCin(),
                formateur.getEmail(),
                formateur.getImage(),
                formateur.getNumeroTel(),
                formateur.getCv(),
                formateur.getSpecialites()
        );
    }

    // Map FormationRequest to Formation entity
    public Formateur toFormateur(FormateurRequest formateurRequest) {
        return Formateur.builder()
                .nom(formateurRequest.nom())
                .prenom(formateurRequest.prenom())
                .email(formateurRequest.email())
                .cin(formateurRequest.cin())
                .userPassword(passwordEncoder.encode(formateurRequest.password()))
                .role(FORMATEUR)
                .image(null)
                .numeroTel(formateurRequest.numeroTel())
                .cv(null)
                .specialites(formateurRequest.specialites())
                .build();
    }
}
