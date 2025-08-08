package com.example.gestionformation.dto;

import com.example.gestionformation.entity.Formateur;
import com.example.gestionformation.entity.User;
public record JwtResponse( String role,  String jwtToken ) {
}