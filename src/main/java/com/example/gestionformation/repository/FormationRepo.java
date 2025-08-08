package com.example.gestionformation.repository;

import com.example.gestionformation.entity.Formation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface FormationRepo extends JpaRepository<Formation, Long> {
    List<Formation> findByTitre(String titre);
    List<Formation> findByNiveau(String niveau);
    List<Formation> findByTagsContaining(String tag);
    List<Formation> findByTagsIn(List<String> tags);

    @Query("SELECT DISTINCT f.tags FROM Formation f")
    List<String> getAllTags();


}
