package com.example.gestionformation.repository;

import com.example.gestionformation.entity.Candidat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CandidatRepo extends JpaRepository<Candidat,Long> {
 Optional<Candidat> findByEmail(String email) ;
 Optional<Candidat> findByCin(String cin);

}
