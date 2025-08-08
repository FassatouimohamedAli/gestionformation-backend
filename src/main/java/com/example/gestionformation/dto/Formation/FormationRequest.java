package com.example.gestionformation.dto.Formation;

import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public record FormationRequest(

                                String titre,
                                String description,
                                int chargeHoraire,
                                MultipartFile programme,
                                String niveau,
                                List<String>tags
) {
}
