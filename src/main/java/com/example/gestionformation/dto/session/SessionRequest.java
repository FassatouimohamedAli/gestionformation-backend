package com.example.gestionformation.dto.session;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateSerializer;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.List;

public record SessionRequest(
        @JsonSerialize(using = LocalDateSerializer.class)  // Optional for custom serialization
        @JsonDeserialize(using = LocalDateDeserializer.class)
         LocalDate dateDebut,
        @JsonSerialize(using = LocalDateSerializer.class)  // Optional for custom serialization
        @JsonDeserialize(using = LocalDateDeserializer.class)
         LocalDate dateFin,
         MultipartFile planning,
         Long formationId,  // To associate the session with a formation
         List<Long>formateurIds,  // List of formateur IDs (max 2)
         List<Long> candidatIds

                                ) {
}
