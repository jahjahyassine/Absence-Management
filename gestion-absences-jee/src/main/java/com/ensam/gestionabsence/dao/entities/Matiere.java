package com.ensam.gestionabsence.dao.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.*;

@Entity
@Table(name = "matieres")
@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class Matiere {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotEmpty
    @Size(max = 20)
    @Column(unique = true, nullable = false, length = 20)
    private String code;
    @NotEmpty
    @Size(max = 100)
    @Column(nullable = false, length = 100)
    private String nom;
    @Size(max = 255)
    @Column(length = 255)
    private String description;
    @Min(0)
    @Column(name = "volume_horaire")
    private Integer volumeHoraire;

}
