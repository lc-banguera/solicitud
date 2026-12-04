package com.yoiner.solicitudes;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.Locale;

@Entity
@Table(name = "solicitudes")
public class Solicitud {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 140)
    private String solicitante;
    @Column(nullable = false, length = 180)
    private String correo;
    @Column(nullable = false, length = 120)
    private String tipo;
    @Column(nullable = false, length = 1600)
    private String detalle;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20)
    private SolicitudEstado estado = SolicitudEstado.PENDIENTE;
    @Column(nullable = false)
    private LocalDateTime fechaSolicitud = LocalDateTime.now();
    private LocalDateTime fechaDecision;
    @Column(length = 140)
    private String administrador;
    @Column(length = 800)
    private String motivo;

    protected Solicitud() {}

    public Solicitud(String solicitante, String correo, String tipo, String detalle) {
        this.solicitante = solicitante;
        this.correo = correo;
        this.tipo = tipo;
        this.detalle = detalle;
    }

    /** Permite cargar solicitudes con una fecha de recepción anterior (datos de prueba). */
    public Solicitud recibidaEn(LocalDateTime fecha) {
        this.fechaSolicitud = fecha;
        return this;
    }

    public void decidir(SolicitudEstado decision, String administrador, String motivo) {
        decidir(decision, administrador, motivo, LocalDateTime.now());
    }

    public void decidir(SolicitudEstado decision, String administrador, String motivo, LocalDateTime cuando) {
        if (estado != SolicitudEstado.PENDIENTE) throw new IllegalStateException("La solicitud ya fue atendida.");
        if (decision != SolicitudEstado.APROBADA && decision != SolicitudEstado.RECHAZADA)
            throw new IllegalArgumentException("La decisión no es válida.");
        if (decision == SolicitudEstado.RECHAZADA && (motivo == null || motivo.isBlank()))
            throw new IllegalArgumentException("Ingresa el motivo del rechazo.");
        this.estado = decision;
        this.administrador = administrador;
        this.motivo = motivo == null || motivo.isBlank() ? null : motivo.trim();
        this.fechaDecision = cuando;
    }

    /** Código corto para mostrar, por ejemplo SOL-0007. */
    public String getCodigo() {
        return id == null ? "SOL-----" : String.format(Locale.ROOT, "SOL-%04d", id);
    }

    public Long getId() { return id; }
    public String getSolicitante() { return solicitante; }
    public String getCorreo() { return correo; }
    public String getTipo() { return tipo; }
    public String getDetalle() { return detalle; }
    public SolicitudEstado getEstado() { return estado; }
    public LocalDateTime getFechaSolicitud() { return fechaSolicitud; }
    public LocalDateTime getFechaDecision() { return fechaDecision; }
    public String getAdministrador() { return administrador; }
    public String getMotivo() { return motivo; }
}
