package com.ensam.gestionabsence.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class EnseignantForm {

    @NotEmpty
    @Size(max = 100)
    private String nom;
    @NotEmpty
    @Size(max = 100)
    private String prenom;
    @NotEmpty
    @Email
    @Size(max = 150)
    private String email;
    @NotEmpty
    @Size(max = 50)
    private String matricule;
    @Size(max = 100)
    private String specialite;
}
