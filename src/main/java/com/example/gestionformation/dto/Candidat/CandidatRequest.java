package com.example.gestionformation.dto.Candidat;

import org.springframework.web.multipart.MultipartFile;

public record CandidatRequest(

                                String nom,
                                String prenom,
                                String email,
                                String cin,

                               String password,
                               MultipartFile image) {
}
