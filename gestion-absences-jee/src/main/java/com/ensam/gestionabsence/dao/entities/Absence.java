package com.ensam.gestionabsence.dao.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "absences", uniqueConstraints = @UniqueConstraint(
        name = "uk_absence_etudiant_seance",
        columnNames = {"etudiant_id", "seance_id"}))
@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class Absence {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotNull
    @Column(name = "date_enregistrement", nullable = false)
    private LocalDateTime dateEnregistrement;
    @Min(0)
    @Column(nullable = false)
    private Integer duree;
    @Size(max = 255)
    @Column(length = 255)
    private String motif;
    // RG06 : une absence est obligatoirement liée à un étudiant et à une séance
    @ToString.Exclude
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "etudiant_id", nullable = false)
    private Etudiant etudiant;
    @ToString.Exclude
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "seance_id", nullable = false)
    private Seance seance;
    @ToString.Exclude
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "enseignant_id", nullable = false)
    private Enseignant enseignant;

}
