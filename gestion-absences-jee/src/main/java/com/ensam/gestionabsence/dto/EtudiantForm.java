package com.ensam.gestionabsence.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
public class EtudiantForm {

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
    private String numeroInscription;
    @NotNull
    private LocalDate dateInscription;
    @NotNull
    private Long classeId;
}
