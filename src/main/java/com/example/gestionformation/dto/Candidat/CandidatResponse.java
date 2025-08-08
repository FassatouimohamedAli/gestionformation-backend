package com.example.gestionformation.dto.Candidat;

public record CandidatResponse( Long id,
                                String nom,
                                String prenom,

                                String email,
                                String cin,
                                String image) {
}

