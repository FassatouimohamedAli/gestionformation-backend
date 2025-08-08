package com.example.gestionformation.service;

import com.example.gestionformation.dto.JwtRequest;
import com.example.gestionformation.dto.JwtResponse;
import com.example.gestionformation.entity.Admin;
import com.example.gestionformation.entity.Candidat;
import com.example.gestionformation.entity.Formateur;
import com.example.gestionformation.entity.User;
import com.example.gestionformation.repository.CandidatRepo;
import com.example.gestionformation.repository.FormateurRepo;
import com.example.gestionformation.repository.FormationRepo;
import com.example.gestionformation.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private CustomUserDetailsService customUserDetailsService;



    @Autowired
    private JwtUtil jwtUtil;

    public JwtResponse authenticate(JwtRequest jwtRequest) {
        try {
            // Authentification via le gestionnaire d'authentification
            System.out.println("aaaaaaaaaaa");
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            jwtRequest.email(),
                            jwtRequest.password()
                    )
            );

            //System.out.println("bbbb");
            // Générer le token JWT
            String token = jwtUtil.generateToken(jwtRequest.email());

            UserDetails userDetails = customUserDetailsService.loadUserByUsername(jwtRequest.email());
            // Déterminer le rôle de l'utilisateur
            String role = determineRole(userDetails);
            // Retourner la réponse avec le token et les informations de l'utilisateur
            return new JwtResponse(role, token);

        } catch (AuthenticationException e) {
            throw new RuntimeException("Authentication failed: " + e.getMessage(), e);
        }
    }

    private String determineRole(UserDetails userDetails) {
        if (userDetails instanceof Candidat candidat) {
            return candidat.getRole().name() ;
        } else if (userDetails instanceof Formateur formateur) {
            return formateur.getRole().name();
        } else if (userDetails instanceof Admin admin) {
            return admin.getRole().name();
        }
        throw new RuntimeException("Impossible de déterminer le rôle de l'utilisateur.");
    }
}
