package com.yoiner.solicitudes;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Reglas del caso de uso «Aprobar / Rechazar solicitud» (no necesita base de datos). */
class SolicitudTest {

    private Solicitud nueva() {
        return new Solicitud("Laura Méndez", "laura.mendez@example.com", "Certificado laboral", "Detalle");
    }

    @Test
    void apruebaYRegistraFechaYAdministrador() {
        Solicitud s = nueva();
        s.decidir(SolicitudEstado.APROBADA, "Camila Ortiz", null);
        assertEquals(SolicitudEstado.APROBADA, s.getEstado());
        assertEquals("Camila Ortiz", s.getAdministrador());
        assertNotNull(s.getFechaDecision());
        assertNull(s.getMotivo());
    }

    @Test
    void rechazarSinMotivoFalla() {
        Solicitud s = nueva();
        assertThrows(IllegalArgumentException.class,
                () -> s.decidir(SolicitudEstado.RECHAZADA, "Camila Ortiz", "   "));
        assertEquals(SolicitudEstado.PENDIENTE, s.getEstado());
    }

    @Test
    void rechazarConMotivoLoGuardaSinEspacios() {
        Solicitud s = nueva();
        s.decidir(SolicitudEstado.RECHAZADA, "Camila Ortiz", "  Falta un documento.  ");
        assertEquals(SolicitudEstado.RECHAZADA, s.getEstado());
        assertEquals("Falta un documento.", s.getMotivo());
    }

    @Test
    void noSePuedeDecidirDosVeces() {
        Solicitud s = nueva();
        s.decidir(SolicitudEstado.APROBADA, "Camila Ortiz", null);
        assertThrows(IllegalStateException.class,
                () -> s.decidir(SolicitudEstado.RECHAZADA, "Andrés Valencia", "Motivo"));
    }

    @Test
    void laDecisionPendienteNoEsValida() {
        assertThrows(IllegalArgumentException.class,
                () -> nueva().decidir(SolicitudEstado.PENDIENTE, "Camila Ortiz", null));
    }
}
