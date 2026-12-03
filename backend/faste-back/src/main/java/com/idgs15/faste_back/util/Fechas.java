package com.idgs15.faste_back.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;

/**
 * Render corre en UTC. Para que el "reto del día" cambie a medianoche de México
 * (y no a las 6 pm), todas las fechas de negocio se calculan con esta zona.
 */
public final class Fechas {

    public static final ZoneId ZONA_MX = ZoneId.of("America/Mexico_City");

    private Fechas() {}

    public static LocalDate hoy() {
        return LocalDate.now(ZONA_MX);
    }

    public static LocalDateTime ahora() {
        return LocalDateTime.now(ZONA_MX);
    }
}
