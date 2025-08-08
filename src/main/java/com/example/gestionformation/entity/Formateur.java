package com.example.gestionformation.entity;

import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;

import lombok.*;
import lombok.experimental.SuperBuilder;

import java.util.List;

@EqualsAndHashCode(callSuper = true)
@SuperBuilder
@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class Formateur extends User {


    private String numeroTel ;
    private String cv  ;

    //@ElementCollection
    private List<String> specialites ;



}
