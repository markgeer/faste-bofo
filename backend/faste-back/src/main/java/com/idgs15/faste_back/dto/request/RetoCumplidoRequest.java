package com.idgs15.faste_back.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RetoCumplidoRequest {

    @NotNull(message = "El reto diario es obligatorio")
    private Integer retoDiarioId;

    @NotBlank(message = "La imagen de la obra es obligatoria")
    @Size(max = 500, message = "La URL de la imagen es demasiado larga")
    private String imagenUrl;

    // public_id que regresa Cloudinary (opcional)
    @Size(max = 255)
    private String imagenPublicId;

    @Size(max = 1000, message = "La descripción no puede exceder 1000 caracteres")
    private String descripcion;
}
