package com.ensam.gestionabsence.dao.entities;

import com.ensam.gestionabsence.dao.enums.Role;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

@Entity
@Table(name = "utilisateurs")
@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class Utilisateur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotEmpty
    @Size(max = 100)
    @Column(nullable = false, length = 100)
    private String nom;
    @NotEmpty
    @Size(max = 100)
    @Column(nullable = false, length = 100)
    private String prenom;
    @NotEmpty
    @Email
    @Size(max = 150)
    @Column(unique = true, nullable = false, length = 150)
    private String email;
    @NotEmpty
    @Column(name = "mot_de_passe", nullable = false)
    private String motDePasse;
    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role;
    @Column(nullable = false)
    private boolean actif;

}
