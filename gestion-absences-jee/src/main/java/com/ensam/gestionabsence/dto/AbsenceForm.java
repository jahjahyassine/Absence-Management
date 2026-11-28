package com.ensam.gestionabsence.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class AbsenceForm {

    @NotNull
    @Min(0)
    private Integer duree;
    @Size(max = 255)
    private String motif;
}
