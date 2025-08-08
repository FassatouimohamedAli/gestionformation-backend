package com.example.gestionformation.dto.Formateur;

import java.util. *;
public record FormateurResponse(
        Long id,
        String nom,
        String prenom,
        String cin,
        String email,
        String image,
        String numeroTel,
        String  cv,
        List<String> specialites) {
}
