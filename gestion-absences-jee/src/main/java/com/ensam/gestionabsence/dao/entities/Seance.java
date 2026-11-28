package com.ensam.gestionabsence.dao.entities;

import com.ensam.gestionabsence.dao.enums.StatutSeance;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "seances")
@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class Seance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotNull
    @Column(name = "date_seance", nullable = false)
    private LocalDate dateSeance;
    @NotNull
    @Column(name = "heure_debut", nullable = false)
    private LocalTime heureDebut;
    @NotNull
    @Column(name = "heure_fin", nullable = false)
    private LocalTime heureFin;
    @NotEmpty
    @Size(max = 50)
    @Column(nullable = false, length = 50)
    private String salle;
    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutSeance statut;
    // RG04 : une séance concerne une seule classe et une seule matière (via l'affectation)
    @ToString.Exclude
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "affectation_id", nullable = false)
    private Affectation affectation;

}
