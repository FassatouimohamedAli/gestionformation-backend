package com.example.gestionformation.repository;

import com.example.gestionformation.entity.Candidat;
import com.example.gestionformation.entity.Formation;
import com.example.gestionformation.entity.Session;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface SessionRepo extends JpaRepository<Session, Long> {
    List<Session> findByDateDebut(LocalDate dateDebut);
    List<Session> findByDateFin(LocalDate dateFin);

    List<Session> findByCandidats_Id(Long candidatId);

    // Rechercher les sessions d'un formateur basé sur l'ID du formateur
    List<Session> findByFormateurs_Id(Long formateurId);


    List<Session> findByFormation_Id(Long formationId);


}
