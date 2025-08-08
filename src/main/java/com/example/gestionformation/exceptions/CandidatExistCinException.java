package com.example.gestionformation.exceptions;

public class CandidatExistCinException extends RuntimeException {
    public CandidatExistCinException(String message) {
        super("Candidat with CIN already exists");
    }
}
