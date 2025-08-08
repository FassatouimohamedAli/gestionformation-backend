package com.example.gestionformation.repository;

import com.example.gestionformation.entity.Candidat;
import com.example.gestionformation.entity.Formateur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.text.Normalizer;
import java.util.Optional;

@Repository
public interface FormateurRepo extends JpaRepository<Formateur,Long> {
    Optional<Formateur> findByEmail(String email) ;
    Optional<Formateur> findByCin(String cin);

}
