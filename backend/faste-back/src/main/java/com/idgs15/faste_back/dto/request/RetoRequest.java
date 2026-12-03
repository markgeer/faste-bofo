package com.idgs15.faste_back.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RetoRequest {

    @NotBlank(message = "El título es obligatorio")
    @Size(max = 200, message = "El título no puede exceder 200 caracteres")
    private String titulo;

    @NotBlank(message = "La descripción es obligatoria")
    private String descripcion;

    @Size(max = 100)
    private String categoria;

    @Pattern(regexp = "fácil|medio|difícil", message = "La dificultad debe ser: fácil, medio o difícil")
    private String dificultad;

    @Min(value = 1, message = "El tiempo estimado debe ser al menos 1 minuto")
    @Max(value = 1440, message = "El tiempo estimado no puede exceder 24 horas")
    private Integer tiempoEstimado;
}
