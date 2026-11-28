package com.ensam.gestionabsence.dao.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.*;

@Entity
@Table(name = "classes")
@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class Classe {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotEmpty
    @Size(max = 100)
    @Column(nullable = false, length = 100)
    private String nom;
    @Size(max = 50)
    @Column(length = 50)
    private String niveau;
    @Size(max = 100)
    @Column(length = 100)
    private String filiere;
    @NotEmpty
    @Size(max = 20)
    @Column(name = "annee_universitaire", nullable = false, length = 20)
    private String anneeUniversitaire;

}
