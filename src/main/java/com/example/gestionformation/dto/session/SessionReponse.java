package com.example.gestionformation.dto.session;

import java.time.LocalDate;
import java.util.List;

public record SessionReponse(
        Long id ,
        LocalDate dateDebut,
        LocalDate dateFin,
        String planning,
        Long formationId,
        List<Long> formateurIds,  // List of formateur IDs (max 2)
        List<Long> candidatIds

) {
}
