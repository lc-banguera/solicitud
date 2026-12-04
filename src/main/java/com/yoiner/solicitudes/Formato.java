package com.yoiner.solicitudes;

import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Locale;

/** Utilidades de presentación para las plantillas: ${@formato.fecha(...)}. */
@Component("formato")
public class Formato {
    private static final Locale ES = Locale.of("es", "CO");
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("d MMM yyyy", ES);
    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm", ES);

    public String fecha(LocalDateTime f) {
        return f == null ? "" : FECHA.format(f).replace(".", "");
    }

    public String fechaHora(LocalDateTime f) {
        return f == null ? "" : fecha(f) + ", " + HORA.format(f);
    }

    public long dias(LocalDateTime f) {
        return f == null ? 0 : ChronoUnit.DAYS.between(f, LocalDateTime.now());
    }

    /** "hace 3 horas", "ayer", "hace 2 semanas"... */
    public String relativo(LocalDateTime f) {
        if (f == null) return "";
        LocalDateTime ahora = LocalDateTime.now();
        long minutos = ChronoUnit.MINUTES.between(f, ahora);
        if (minutos < 1) return "justo ahora";
        if (minutos < 60) return "hace " + minutos + (minutos == 1 ? " minuto" : " minutos");
        long horas = ChronoUnit.HOURS.between(f, ahora);
        if (horas < 24) return "hace " + horas + (horas == 1 ? " hora" : " horas");
        long dias = ChronoUnit.DAYS.between(f.toLocalDate(), ahora.toLocalDate());
        if (dias == 1) return "ayer";
        if (dias < 14) return "hace " + dias + " días";
        if (dias < 60) return "hace " + (dias / 7) + " semanas";
        return fecha(f);
    }

    /** Iniciales (máximo dos) para el avatar. */
    public String iniciales(String nombre) {
        if (nombre == null || nombre.isBlank()) return "?";
        String[] partes = nombre.trim().split("\\s+");
        String primera = partes[0].substring(0, 1);
        String ultima = partes.length > 1 ? partes[partes.length - 1].substring(0, 1) : "";
        return (primera + ultima).toUpperCase(ES);
    }

    /** Matiz (0-359) estable por nombre, para colorear el avatar. */
    public int tono(String nombre) {
        return nombre == null ? 220 : Math.floorMod(nombre.hashCode(), 360);
    }
}
