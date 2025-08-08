package com.example.gestionformation.dto.Formation;

import com.example.gestionformation.dto.Formateur.FormateurRequest;
import com.example.gestionformation.dto.Formateur.FormateurResponse;
import com.example.gestionformation.entity.Formation;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class FormationMapper {

    public FormationResponse toResponse(Formation formation) {
        return new FormationResponse(
                formation.getId(),
                formation.getTitre(),
                formation.getDescription(),
                formation.getChargeHoraire(),
                formation.getProgramme(),
                formation.getNiveau(),
                formation.getTags()
        );
    }

    public Formation toFormation(FormationRequest formationRequest){
        return Formation.builder()
                .titre(formationRequest.titre())
                .description(formationRequest.description())
                .chargeHoraire(formationRequest.chargeHoraire())
                .programme(null)
                .niveau(formationRequest.niveau())
                .tags(formationRequest.tags())
                .build();
    }
}
