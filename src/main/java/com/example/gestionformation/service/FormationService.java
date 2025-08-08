package com.example.gestionformation.service;

import com.example.gestionformation.dto.Formation.FormationMapper;
import com.example.gestionformation.dto.Formation.FormationRequest;
import com.example.gestionformation.dto.Formation.FormationResponse;
import com.example.gestionformation.entity.Formation;
import com.example.gestionformation.file.FileStorageService;
import com.example.gestionformation.repository.FormationRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
@Service
public class FormationService {

    @Autowired
    private FormationRepo formationRepo;

    @Autowired
    private FormationMapper formationMapper;

    @Autowired
    private FileStorageService fileStorageService;


    public FormationResponse createFormation(FormationRequest formationRequest) {

        Formation formationSave = formationMapper.toFormation(formationRequest);

     if (formationRequest.tags() != null) {
         List<String> updatedTags = formationRequest.tags().stream()
                 .map(tag -> tag.startsWith("#") ? tag : "#" + tag) // Add '#' to each tag if it's not already present
                 .collect(Collectors.toList());
         formationSave.setTags(updatedTags);
     }

        if (formationRequest.programme() != null && !formationRequest.programme().isEmpty()) {
            if (fileStorageService.isPdfFile(formationRequest.programme())) {
             String  programeFileName = fileStorageService.saveFile(formationRequest.programme());
                        System.out.println("CV saved with name: " + programeFileName);
                formationSave.setProgramme(programeFileName);
            } else {
                throw new IllegalArgumentException("Invalid CV file: Only PDFs are allowed");
            }
        } else {
            System.out.println("No CV to save");
        }

        return  formationMapper.toResponse(formationRepo.save(formationSave));
    }

    public List<Formation> getAllFormations() {
        return formationRepo.findAll();
    }

    public Formation getFormationById(Long id) {
        return  formationRepo.findById(id).get();
    }

    public List<Formation> getForamtionByNiveau(String niveau){
        return formationRepo.findByNiveau(niveau);
    }
    public List<Formation> getFormationByTitre(String titre){
        return formationRepo.findByTitre(titre);
    }


    public FormationResponse updateFormation(Long id, FormationRequest formationRequest) {
        Optional<Formation> optionalFormation = formationRepo.findById(id);
        if (optionalFormation.isEmpty()) {
            throw new IllegalArgumentException("Formation not found with id: " + id);
        }

        Formation formationExist = optionalFormation.get();

        if (formationRequest.titre() != null) {
            formationExist.setTitre(formationRequest.titre());
        }
        if (formationRequest.description() != null) {
            formationExist.setDescription(formationRequest.description());
        }
        if (formationRequest.chargeHoraire() != formationExist.getChargeHoraire()) {
            formationExist.setChargeHoraire(formationRequest.chargeHoraire());
        }
        if (formationRequest.tags() != null) {
            List<String> updatedTags = formationRequest.tags().stream()
                    .map(tag -> tag.startsWith("#") ? tag : "#" + tag)
                    .collect(Collectors.toList());
            formationExist.setTags(updatedTags);
        }
        if (formationRequest.programme() != null && !formationRequest.programme().isEmpty()) {
            if (fileStorageService.isPdfFile(formationRequest.programme())) {
                String programeFileName = fileStorageService.saveFile(formationRequest.programme());
                formationExist.setProgramme(programeFileName);
            } else {
                throw new IllegalArgumentException("Invalid file: Only PDFs are allowed");
            }
        }

        return formationMapper.toResponse(formationRepo.save(formationExist));
    }

    public Resource downloadProgramme(Long id) {
        Formation f = formationRepo.findById(id).get();
         String programmName = f.getProgramme();
         return fileStorageService.loadFileAsResource(programmName);


    }


    public void deleteFormation(Long id) {
        if (!formationRepo.existsById(id)) {
            throw new IllegalArgumentException("Formation not found with id: " + id);
        }
        formationRepo.deleteById(id);
    }


    public List<String> getAllTags() {
        return formationRepo.getAllTags();  // Appel de la méthode pour récupérer tous les tags
    }


//    public List<FormationResponse> filterFormationsByTag(String tag) {
//        if (tag == null || tag.isEmpty()) {
//            throw new IllegalArgumentException("Tag cannot be null or empty");
//        }
//
////         Ensure the tag includes the '#' symbol
//        if (!tag.startsWith("#")) {
//            tag = "#" + tag; // Add '#' if it's missing
//        }
//
//
//
//        List<Formation> formations = formationRepo.findByTagsContaining(tag);
//        return formations.stream()
//                .map(formationMapper::toResponse) // Convert Formation to FormationResponse
//                .collect(Collectors.toList());
//    }

public List<FormationResponse> filterFormationsByTags(List<String> tags) {
    if (tags == null || tags.isEmpty()) {
        throw new IllegalArgumentException("Tags cannot be null or empty");
    }

    // Ensure each tag includes the '#' symbol if missing
    tags = tags.stream()
            .map(tag -> tag.startsWith("#") ? tag : "#" + tag) // Add '#' if missing
            .collect(Collectors.toList());

    // Assuming you want to filter formations that match at least one of the tags
    List<Formation> formations = formationRepo.findByTagsIn(tags);

    return formations.stream()
            .map(formationMapper::toResponse) // Convert Formation to FormationResponse
            .collect(Collectors.toList());
}


}
