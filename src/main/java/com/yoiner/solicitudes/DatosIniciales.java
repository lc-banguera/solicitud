package com.yoiner.solicitudes;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.text.Normalizer;
import java.time.LocalDateTime;
import java.util.Locale;

/**
 * Datos de prueba realistas: 10 pendientes (de hoy a hace dos semanas), 8 aprobadas y 5 rechazadas
 * con su motivo. Las fechas son relativas al momento de arranque, así la bandeja siempre se ve viva.
 * Los correos usan example.com (dominio reservado) para no escribirle a nadie por accidente.
 */
@Configuration
public class DatosIniciales {
    private static final String CAMILA = "Camila Ortiz";
    private static final String ANDRES = "Andrés Valencia";

    private static final String LABORAL = "Certificado laboral";
    private static final String INGRESOS = "Certificado de ingresos y retenciones";
    private static final String ESTUDIOS = "Constancia de estudios";
    private static final String NOTAS = "Certificado de notas";
    private static final String PAZ = "Paz y salvo";
    private static final String PRACTICAS = "Constancia de prácticas";

    @Bean
    CommandLineRunner cargarEjemplos(SolicitudRepository solicitudes,
                                     NotificacionRepository notificaciones,
                                     @Value("${app.seed.enabled:true}") boolean activo,
                                     @Value("${app.seed.reset:false}") boolean reiniciar) {
        return args -> {
            if (!activo) return;
            if (reiniciar) {
                notificaciones.deleteAll();
                solicitudes.deleteAll();
            }
            if (solicitudes.count() > 0) return;

            LocalDateTime ahora = LocalDateTime.now();

            // ---- Pendientes (la primera es la más reciente) ----
            pendiente(solicitudes, ahora.minusHours(2), "Laura Méndez", LABORAL,
                    "Necesito un certificado laboral para un trámite de crédito de vivienda en el banco. Por favor incluir cargo, fecha de ingreso y salario básico.");
            pendiente(solicitudes, ahora.minusHours(20), "Carlos Rojas", INGRESOS,
                    "Requiero el certificado de ingresos y retenciones de 2025 para presentar mi declaración de renta antes del vencimiento.");
            pendiente(solicitudes, ahora.minusHours(31), "Mariana Torres", ESTUDIOS,
                    "Solicito constancia de estudios vigente para adjuntarla al proceso de renovación de matrícula en la universidad.");
            pendiente(solicitudes, ahora.minusDays(3).minusHours(4), "Jesús Torres", PAZ,
                    "Mi contrato termina a fin de mes y necesito el paz y salvo para cerrar el proceso de retiro.");
            pendiente(solicitudes, ahora.minusDays(4).minusHours(1), "Ander Torres", NOTAS,
                    "Necesito el certificado de notas del segundo semestre para aplicar a una beca de movilidad académica.");
            pendiente(solicitudes, ahora.minusDays(6).minusHours(6), "Fernando Carabalí", PRACTICAS,
                    "Terminé mis prácticas profesionales en octubre y requiero la constancia con intensidad horaria para entregarla en mi facultad.");
            pendiente(solicitudes, ahora.minusDays(8).minusHours(3), "Einer Portocarrero", LABORAL,
                    "Solicito certificado laboral con las funciones del cargo; el consulado lo exige para un trámite de visa de estudios.");
            pendiente(solicitudes, ahora.minusDays(9).minusHours(5), "Carlos Felipe Ruiz", INGRESOS,
                    "Necesito el certificado de ingresos de los últimos tres años para un trámite de crédito.");
            pendiente(solicitudes, ahora.minusDays(11).minusHours(2), "Valentina Cuero", ESTUDIOS,
                    "Requiero constancia de estudios con intensidad horaria para solicitar el subsidio de transporte.");
            pendiente(solicitudes, ahora.minusDays(13).minusHours(7), "Johan Angulo", PAZ,
                    "Necesito el paz y salvo de biblioteca y cartera para poder reclamar mi diploma.");

            // ---- Aprobadas ----
            aprobada(solicitudes, notificaciones, ahora.minusDays(15), 20, CAMILA, "Daniela Ocoró", LABORAL,
                    "Solicito certificado laboral con tiempo de servicio para un trámite de arrendamiento.");
            aprobada(solicitudes, notificaciones, ahora.minusDays(16), 26, ANDRES, "Sebastián Hurtado", ESTUDIOS,
                    "Necesito constancia de estudios para afiliarme como beneficiario a la EPS de mi madre.");
            aprobada(solicitudes, notificaciones, ahora.minusDays(18), 30, CAMILA, "Luisa Fernanda Mosquera", NOTAS,
                    "Requiero el certificado de notas del último año para postularme a un intercambio.");
            aprobada(solicitudes, notificaciones, ahora.minusDays(20), 18, ANDRES, "Brayan Caicedo", INGRESOS,
                    "Solicito el certificado de ingresos y retenciones de 2025 para declarar renta.");
            aprobada(solicitudes, notificaciones, ahora.minusDays(22), 44, CAMILA, "Karen Bonilla", LABORAL,
                    "Necesito certificado laboral con salario para solicitar una tarjeta de crédito.");
            aprobada(solicitudes, notificaciones, ahora.minusDays(24), 36, ANDRES, "Mateo Restrepo", PRACTICAS,
                    "Pido la constancia de prácticas con fechas y horas cumplidas para mi opción de grado.");
            aprobada(solicitudes, notificaciones, ahora.minusDays(27), 22, CAMILA, "Yuliana Perlaza", PAZ,
                    "Necesito el paz y salvo para cerrar mi matrícula del semestre anterior.");
            aprobada(solicitudes, notificaciones, ahora.minusDays(30), 52, ANDRES, "Santiago Arboleda", ESTUDIOS,
                    "Solicito constancia de estudios para presentarla en mi trabajo y acceder al permiso de estudio.");

            // ---- Rechazadas (con motivo) ----
            rechazada(solicitudes, notificaciones, ahora.minusDays(17), 12, CAMILA, "Andrea Palacios", LABORAL,
                    "Requiero certificado laboral para un trámite bancario.",
                    "El contrato registrado no alcanza los 30 días de vinculación que exige el procedimiento. Puedes volver a solicitarlo cuando los cumplas.");
            rechazada(solicitudes, notificaciones, ahora.minusDays(19), 28, ANDRES, "Julián Mena", PAZ,
                    "Necesito el paz y salvo para tramitar mi grado.",
                    "Tienes un préstamo de biblioteca sin devolver (código 4471). Regulariza el préstamo y envía la solicitud de nuevo.");
            rechazada(solicitudes, notificaciones, ahora.minusDays(21), 15, CAMILA, "Natalia Quiñones", NOTAS,
                    "Solicito certificado de notas con sello de la facultad.",
                    "El documento de identidad adjunto no coincide con el registrado en la matrícula. Actualiza tus datos y radica de nuevo.");
            rechazada(solicitudes, notificaciones, ahora.minusDays(25), 40, ANDRES, "Esteban Riascos", INGRESOS,
                    "Necesito el certificado de ingresos y retenciones de 2026.",
                    "El año gravable solicitado aún no está cerrado. Podrás pedirlo cuando contabilidad publique las certificaciones.");
            rechazada(solicitudes, notificaciones, ahora.minusDays(28), 8, CAMILA, "Paola Castillo", ESTUDIOS,
                    "Solicito otra constancia de estudios para mi EPS.",
                    "Ya existe una constancia vigente emitida hace cinco días; la enviamos a tu correo en ese momento. Revisa tu bandeja de spam.");
        };
    }

    private static Solicitud nueva(LocalDateTime recibida, String nombre, String tipo, String detalle) {
        return new Solicitud(nombre, correoDe(nombre), tipo, detalle).recibidaEn(recibida);
    }

    private static void pendiente(SolicitudRepository repo, LocalDateTime recibida, String nombre, String tipo, String detalle) {
        repo.save(nueva(recibida, nombre, tipo, detalle));
    }

    private static void aprobada(SolicitudRepository repo, NotificacionRepository avisos, LocalDateTime recibida, int horasEnResolver,
                                 String administrador, String nombre, String tipo, String detalle) {
        decidida(repo, avisos, recibida, horasEnResolver, administrador, SolicitudEstado.APROBADA, null, nombre, tipo, detalle);
    }

    private static void rechazada(SolicitudRepository repo, NotificacionRepository avisos, LocalDateTime recibida, int horasEnResolver,
                                  String administrador, String nombre, String tipo, String detalle, String motivo) {
        decidida(repo, avisos, recibida, horasEnResolver, administrador, SolicitudEstado.RECHAZADA, motivo, nombre, tipo, detalle);
    }

    private static void decidida(SolicitudRepository repo, NotificacionRepository avisos, LocalDateTime recibida, int horasEnResolver,
                                 String administrador, SolicitudEstado decision, String motivo,
                                 String nombre, String tipo, String detalle) {
        Solicitud solicitud = nueva(recibida, nombre, tipo, detalle);
        LocalDateTime decidida = recibida.plusHours(horasEnResolver);
        solicitud.decidir(decision, administrador, motivo, decidida);
        repo.save(solicitud);

        String resultado = decision == SolicitudEstado.APROBADA ? "aprobada" : "rechazada";
        String mensaje = "Hola " + nombre + ",\n\nTu solicitud de " + tipo + " fue " + resultado + ".";
        if (motivo != null) mensaje += "\n\nMotivo: " + motivo;
        mensaje += "\n\nEquipo de gestión";
        avisos.save(new Notificacion(solicitud.getCorreo(), "Actualización de tu solicitud " + tipo, mensaje, "ENVIADA")
                .conFecha(decidida));
    }

    /** "Luisa Fernanda Mosquera" -> luisa.mosquera@example.com (sin tildes). */
    private static String correoDe(String nombre) {
        String limpio = Normalizer.normalize(nombre, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT)
                .trim();
        String[] partes = limpio.split("\\s+");
        String usuario = partes.length > 1 ? partes[0] + "." + partes[partes.length - 1] : partes[0];
        return usuario + "@example.com";
    }
}
