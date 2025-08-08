package com.example.gestionformation.dto.Formation;

import java.util.List;

public record FormationResponse(
        Long id,
        String titre,
        String description,
        int chargeHoraire,
        String programme, // URL ou chemin du fichier PDF
        String niveau,
        List<String> tags
) {
}
