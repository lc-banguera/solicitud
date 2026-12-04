package com.yoiner.solicitudes;

public enum SolicitudEstado {
    PENDIENTE("Pendiente", "pending"),
    APROBADA("Aprobada", "approved"),
    RECHAZADA("Rechazada", "rejected");

    private final String etiqueta;
    private final String clase;

    SolicitudEstado(String etiqueta, String clase) {
        this.etiqueta = etiqueta;
        this.clase = clase;
    }

    /** Texto que se muestra en pantalla. */
    public String getEtiqueta() { return etiqueta; }

    /** Sufijo de clase CSS (badge-pending, badge-approved, badge-rejected). */
    public String getClase() { return clase; }
}
