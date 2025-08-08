package com.example.gestionformation.service;

import com.example.gestionformation.entity.Admin;
import com.example.gestionformation.entity.Candidat;
import com.example.gestionformation.entity.Formateur;
import com.example.gestionformation.repository.AdminRepo;
import com.example.gestionformation.repository.CandidatRepo;
import com.example.gestionformation.repository.FormateurRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {


    @Autowired
    private AdminRepo adminRepo;
    @Autowired
    private CandidatRepo candidatRepo;
    @Autowired
    private FormateurRepo formateurRepo;


    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Candidat candidate = candidatRepo.findByEmail(email)
                .orElse(null);

        if (candidate != null) {
            return candidate;
        }

        Formateur foramteur = formateurRepo.findByEmail(email)
                .orElse(null);

        if (foramteur != null) {
            return foramteur;
        }

        Admin admin = adminRepo.findByEmail(email)
                .orElse(null);

        if (admin != null) {
            return admin;
        }

        throw new UsernameNotFoundException("User not found with email: " + email);
    }

}