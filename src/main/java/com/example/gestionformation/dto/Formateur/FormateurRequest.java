package com.example.gestionformation.dto.Formateur;

import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public record FormateurRequest(

        String nom,
        String prenom,
        String cin,
        String email,
        String password,
        MultipartFile image,
        String numeroTel,
        MultipartFile cv ,
        List<String> specialites
        ) {
}
