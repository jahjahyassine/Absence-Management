package com.ensam.gestionabsence.dao.entities;

import com.ensam.gestionabsence.dao.enums.StatutJustificatif;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "justificatifs")
@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class Justificatif {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotEmpty
    @Size(max = 255)
    @Column(nullable = false, length = 255)
    private String motif;
    @NotEmpty
    @Size(max = 255)
    @Column(name = "chemin_fichier", nullable = false, length = 255)
    private String cheminFichier;
    @NotNull
    @Column(name = "date_soumission", nullable = false)
    private LocalDateTime dateSoumission;
    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutJustificatif statut;
    @Size(max = 255)
    @Column(name = "commentaire_admin", length = 255)
    private String commentaireAdmin;
    @Column(name = "date_traitement")
    private LocalDateTime dateTraitement;
    @ToString.Exclude
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "absence_id", nullable = false)
    private Absence absence;
    @ToString.Exclude
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "administrateur_id")
    private Utilisateur administrateur;

}
