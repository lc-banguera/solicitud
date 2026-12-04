package com.yoiner.solicitudes;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "notificaciones")
public class Notificacion {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 180)
    private String destinatario;
    @Column(nullable = false, length = 160)
    private String asunto;
    @Column(nullable = false, length = 1200)
    private String mensaje;
    @Column(nullable = false, length = 32)
    private String estado;
    @Column(nullable = false)
    private LocalDateTime fechaCreacion = LocalDateTime.now();

    protected Notificacion() {}

    public Notificacion(String destinatario, String asunto, String mensaje, String estado) {
        this.destinatario = destinatario;
        this.asunto = asunto;
        this.mensaje = mensaje;
        this.estado = estado;
    }

    /** Permite registrar avisos históricos (datos de prueba). */
    public Notificacion conFecha(LocalDateTime fecha) {
        this.fechaCreacion = fecha;
        return this;
    }

    public void marcar(String estado) { this.estado = estado; }
    public String getEstado() { return estado; }
}
