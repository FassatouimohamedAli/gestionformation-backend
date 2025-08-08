package com.example.gestionformation.service;

import com.example.gestionformation.dto.Candidat.CandidatRequest;
import com.example.gestionformation.dto.Candidat.CandidatResponse;
import com.example.gestionformation.dto.Candidat.CandidatMapper;
import com.example.gestionformation.dto.Formateur.FormateurMapper;
import com.example.gestionformation.dto.Formateur.FormateurRequest;
import com.example.gestionformation.dto.Formateur.FormateurResponse;
import com.example.gestionformation.entity.Candidat;
import com.example.gestionformation.entity.Formateur;
import com.example.gestionformation.exceptions.CandidatExistCinException;
import com.example.gestionformation.exceptions.CandidatExistEmailException;
import com.example.gestionformation.file.FileStorageService;
import com.example.gestionformation.repository.CandidatRepo;
import com.example.gestionformation.repository.FormateurRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    @Autowired
    private FormateurRepo formateurRepo ;
    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private CandidatRepo candidatRepo ;

    @Autowired
    private FileStorageService fileStorageService;
    @Autowired
    private CandidatMapper candidatMapper;
    @Autowired
    private FormateurMapper formateurMapper;

    public String Bonjour() {
        return "Bonjour Admin";  // Retourne un message simple
    }



    public FormateurResponse saveFormateur(FormateurRequest formateurRequest) {


        if (formateurRepo.findByEmail(formateurRequest.email()).isPresent()){
            throw new IllegalArgumentException("Formateur with Email already exists");
        }

        if (formateurRepo.findByCin(formateurRequest.cin()).isPresent()){
            throw new IllegalArgumentException("Formateur with CIN already exists");
        }
        String imageName = null;
        String cvName = null ;

        if (formateurRequest.image() != null && !formateurRequest.image().isEmpty()) {
            imageName = fileStorageService.saveFile(formateurRequest.image());
            System.out.println("Image saved with name: " + imageName);
        }else {
            System.out.println("No image to save");
        }

        if (formateurRequest.cv() != null && !formateurRequest.cv().isEmpty()) {
            if (fileStorageService.isPdfFile(formateurRequest.cv())) {
                cvName = fileStorageService.saveFile(formateurRequest.cv());
                System.out.println("CV saved with name: " + cvName);
            } else {
                throw new IllegalArgumentException("Invalid CV file: Only PDFs are allowed");
            }
        } else {
            System.out.println("No CV to save");
        }
        // formateurreq to objet formateur
        Formateur formateur = formateurMapper.toFormateur(formateurRequest);
        formateur.setCv(cvName);
        formateur.setImage(imageName);
        //objet formateur to response(formateur response
        return formateurMapper.toResponse(formateurRepo.save(formateur)) ;


    }

    public CandidatResponse saveCandidat(CandidatRequest candidatRequest) {

        if (candidatRepo.findByEmail(candidatRequest.email()).isPresent()){
            throw new CandidatExistEmailException("Candidat with Email already exists");
        }

        if (candidatRepo.findByCin(candidatRequest.cin()).isPresent()){
            throw new CandidatExistCinException("Candidat with CIN already exists");
        }
        String imageName = null;
        if (candidatRequest.image() != null && !candidatRequest.image().isEmpty()) {
            imageName = fileStorageService.saveFile(candidatRequest.image());
        }
        // candidatreq to objet candidat
        Candidat candidat = candidatMapper.toCandidate(candidatRequest);

        candidat.setImage(imageName);
        //objet candidat to response(candidat response
        return candidatMapper.toResponse(candidatRepo.save(candidat));
    }

    public List<Formateur> GetAllFormateur(){
        return formateurRepo.findAll();
    }
    public List<Candidat> getAllCandidat(){return candidatRepo.findAll();}
    public Formateur GetFormateurById(Long id ) {
        return formateurRepo.findById(id).get();
    }

    public CandidatResponse GetCadidatById(Long id ) {
        Candidat  candidat = candidatRepo.findById(id).get();
        return candidatMapper.toResponse(candidat);
    }

    //les deux candidat et formateur
    public void DeleteUser(Long id) {
        // Rechercher l'utilisateur dans le repository des formateurs
        Optional<Formateur> formateurOptional = formateurRepo.findById(id);

        if (formateurOptional.isPresent()) {
            // Supprimer le formateur si trouvé
            formateurRepo.delete(formateurOptional.get());
            return;
        }

        // Si aucun formateur trouvé, rechercher dans le repository des candidats
        Optional<Candidat> candidatOptional = candidatRepo.findById(id);

        if (candidatOptional.isPresent()) {
            // Supprimer le candidat si trouvé
            candidatRepo.delete(candidatOptional.get());
            return;
        }

        // Si ni formateur ni candidat n'est trouvé, lever une exception
        throw new IllegalArgumentException("User not found");
    }


    //patch methode
    public FormateurResponse updateUserForamteur(Long id, FormateurRequest UpdateFormateurRequest) {
        System.out.println(id);
        Formateur existformateur = formateurRepo.findById(id).get();

        if (existformateur == null) {
            System.out.println(id);
            throw new IllegalArgumentException(" formateur not found ");
        }

        if (UpdateFormateurRequest.nom() != null) {
            existformateur.setNom(UpdateFormateurRequest.nom());
        }
        if (UpdateFormateurRequest.prenom() != null) {
            existformateur.setPrenom(UpdateFormateurRequest.prenom());
        }

        if (UpdateFormateurRequest.email() != null) {
            existformateur.setEmail(UpdateFormateurRequest.email());
        }

        if (UpdateFormateurRequest.numeroTel() != null) {
            existformateur.setNumeroTel(UpdateFormateurRequest.numeroTel());
        }
        if (UpdateFormateurRequest.cin() != null) {
            existformateur.setCin(UpdateFormateurRequest.cin());
        }

        if (UpdateFormateurRequest.password() != null) {
            existformateur.setUserPassword(passwordEncoder.encode(UpdateFormateurRequest.password()));
        }

        if (UpdateFormateurRequest.image() != null && !UpdateFormateurRequest.image().isEmpty()) {
            String imageName = fileStorageService.saveFile(UpdateFormateurRequest.image());
            if (existformateur.getImage() != null) {
                fileStorageService.deleteFile(existformateur.getImage());
            }
            existformateur.setImage(imageName);
        }


        if (UpdateFormateurRequest.cv() != null && !UpdateFormateurRequest.cv().isEmpty()) {
            if (fileStorageService.isPdfFile(UpdateFormateurRequest.cv())) {
                String cvName = fileStorageService.saveFile(UpdateFormateurRequest.cv());
                if (existformateur.getCv() != null) {
                    fileStorageService.deleteFile(existformateur.getCv());
                }
                existformateur.setCv(cvName);
            } else {
                throw new IllegalArgumentException("Invalid CV file: Only PDFs are allowed");
            }
        }


        if (UpdateFormateurRequest.specialites() != null && !UpdateFormateurRequest.specialites().isEmpty()) {
            existformateur.setSpecialites(UpdateFormateurRequest.specialites());
        }



        // Sauvegarder les modifications
        return formateurMapper.toResponse(formateurRepo.save(existformateur));

    }



    public CandidatResponse updateUserCandidat(Long id, CandidatRequest UpdateCandidatRequest) {
        System.out.println(id);
        Candidat existCondidat = candidatRepo.findById(id).get();

        if (existCondidat == null) {
            System.out.println(id);
            throw new IllegalArgumentException(" Condidat not found ");
        }

        if (UpdateCandidatRequest.nom() != null) {
            existCondidat.setNom(UpdateCandidatRequest.nom());
        }
        if (UpdateCandidatRequest.prenom() != null) {
            existCondidat.setPrenom(UpdateCandidatRequest.prenom());
        }
        if (UpdateCandidatRequest.cin() != null) {
            existCondidat.setCin(UpdateCandidatRequest.cin());
        }


        if (UpdateCandidatRequest.email() != null) {
            existCondidat.setEmail(UpdateCandidatRequest.email());
        }


        if (UpdateCandidatRequest.password() != null) {
            existCondidat.setUserPassword(passwordEncoder.encode(UpdateCandidatRequest.password()));
        }

        if (UpdateCandidatRequest.image() != null && !UpdateCandidatRequest.image().isEmpty()) {
            String imageName = fileStorageService.saveFile(UpdateCandidatRequest.image());
            if (existCondidat.getImage() != null) {
                fileStorageService.deleteFile(existCondidat.getImage());
            }
            existCondidat.setImage(imageName);
        }


        // Sauvegarder les modifications
        return candidatMapper.toResponse(candidatRepo.save(existCondidat));

    }


    }



