package com.ensam.gestionabsence.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

@Data
@NoArgsConstructor
public class JustificatifForm {

    @NotNull
    private Long absenceId;
    @NotEmpty
    @Size(max = 255)
    private String motif;
    @NotNull
    private MultipartFile fichier;
}
