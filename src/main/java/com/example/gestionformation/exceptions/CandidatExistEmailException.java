package com.example.gestionformation.exceptions;

public class CandidatExistEmailException extends RuntimeException {
    public CandidatExistEmailException(String message) {
        super("Candidat with Email already exists");
    }
}
