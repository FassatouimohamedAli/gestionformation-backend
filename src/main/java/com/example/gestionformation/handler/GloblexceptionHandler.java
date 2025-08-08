package com.example.gestionformation.handler;

import com.example.gestionformation.exceptions.CandidatExistEmailException;
import com.example.gestionformation.exceptions.CandidatRegistreException;
import com.example.gestionformation.exceptions.CandidatSessionException;
import com.example.gestionformation.exceptions.FormateurSessionException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GloblexceptionHandler {
    @ExceptionHandler(CandidatExistEmailException.class)
    public ResponseEntity<String> handleCandidatExistException(CandidatExistEmailException e) {
        return new ResponseEntity<>(e.getMessage(), HttpStatus.CONFLICT);
    }

    @ExceptionHandler(FormateurSessionException.class)
    public ResponseEntity<String> FormateurSessionException (FormateurSessionException e) {
        return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(CandidatSessionException.class)
    public ResponseEntity<String> CandidatSessionException (CandidatSessionException e) {
        return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(CandidatRegistreException.class)
    public ResponseEntity<String> CandidatRegistre (CandidatRegistreException e) {
        return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
    }






    }
