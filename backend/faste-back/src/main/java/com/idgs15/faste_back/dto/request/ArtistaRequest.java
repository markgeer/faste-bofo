package com.idgs15.faste_back.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ArtistaRequest {

    @NotBlank(message = "El nombre del artista es obligatorio")
    @Size(max = 150, message = "El nombre no puede exceder 150 caracteres")
    private String nombre;

    private String bio;

    @NotBlank(message = "La imagen del artista es obligatoria")
    @Size(max = 500, message = "La URL de la imagen es demasiado larga")
    private String imagenUrl;

    @Size(max = 100)
    private String pais;

    private String fechaNacimiento; // ✅ String para recibir formato "1907-07-06"
}
