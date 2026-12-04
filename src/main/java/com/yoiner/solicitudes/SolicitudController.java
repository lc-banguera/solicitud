package com.yoiner.solicitudes;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.NoSuchElementException;

/**
 * Los avisos viajan en la URL (?aviso=...) y no en la sesión: así la app funciona igual
 * en plataformas que reparten las peticiones entre varias instancias.
 */
@Controller
public class SolicitudController {
    private final SolicitudService service;
    private final String administrador;

    public SolicitudController(SolicitudService service,
                               @Value("${app.administrador:Administrador}") String administrador) {
        this.service = service;
        this.administrador = administrador;
    }

    @GetMapping("/")
    public String inicio(@RequestParam(defaultValue = "pendientes") String vista,
                         @RequestParam(required = false) String aviso,
                         @RequestParam(required = false) String correo,
                         @RequestParam(required = false) String error,
                         Model model) {
        SolicitudEstado estado = switch (vista) {
            case "aprobadas" -> SolicitudEstado.APROBADA;
            case "rechazadas" -> SolicitudEstado.RECHAZADA;
            case "pendientes" -> SolicitudEstado.PENDIENTE;
            default -> null;
        };
        String vistaActual = estado == null ? "todas" : vista;
        List<Solicitud> registros = switch (vistaActual) {
            case "pendientes" -> service.pendientes();
            case "todas" -> service.todas();
            default -> service.porEstado(estado);
        };

        long pendientes = service.contar(SolicitudEstado.PENDIENTE);
        long aprobadas = service.contar(SolicitudEstado.APROBADA);
        long rechazadas = service.contar(SolicitudEstado.RECHAZADA);

        model.addAttribute("solicitudes", registros);
        model.addAttribute("vista", vistaActual);
        model.addAttribute("tituloVista", switch (vistaActual) {
            case "pendientes" -> "Solicitudes pendientes";
            case "aprobadas" -> "Solicitudes aprobadas";
            case "rechazadas" -> "Solicitudes rechazadas";
            default -> "Historial de solicitudes";
        });
        model.addAttribute("pendientes", pendientes);
        model.addAttribute("aprobadas", aprobadas);
        model.addAttribute("rechazadas", rechazadas);
        model.addAttribute("total", pendientes + aprobadas + rechazadas);
        model.addAttribute("tipos", registros.stream().map(Solicitud::getTipo).distinct().sorted().toList());
        model.addAttribute("masAntigua", registros.isEmpty() || estado != SolicitudEstado.PENDIENTE
                ? null : registros.get(0).getFechaSolicitud());
        model.addAttribute("aviso", mensajeAviso(aviso, correo));
        model.addAttribute("error", mensajeError(error));
        return "solicitudes";
    }

    @GetMapping("/solicitudes/{id}")
    public String detalle(@PathVariable long id,
                          @RequestParam(required = false) String error,
                          Model model) {
        model.addAttribute("solicitud", service.buscar(id));
        model.addAttribute("error", mensajeError(error));
        return "detalle";
    }

    @PostMapping("/solicitudes/{id}/decision")
    public String decidir(@PathVariable long id,
                          @RequestParam SolicitudEstado decision,
                          @RequestParam(required = false) String motivo) {
        if (decision == SolicitudEstado.RECHAZADA && (motivo == null || motivo.isBlank())) {
            return "redirect:/solicitudes/" + id + "?error=motivo";
        }
        try {
            String notificacion = service.decidir(id, decision, administrador, motivo);
            String resultado = decision == SolicitudEstado.APROBADA ? "aprobada" : "rechazada";
            return "redirect:/?aviso=" + resultado + "&correo=" + notificacion;
        } catch (IllegalStateException ex) {
            return "redirect:/solicitudes/" + id + "?error=atendida";
        } catch (IllegalArgumentException ex) {
            return "redirect:/solicitudes/" + id + "?error=invalida";
        }
    }

    @ExceptionHandler(NoSuchElementException.class)
    public String solicitudNoEncontrada() {
        return "redirect:/?error=noexiste";
    }

    private static String mensajeAviso(String aviso, String correo) {
        if (aviso == null) return null;
        String base = switch (aviso) {
            case "aprobada" -> "Solicitud aprobada.";
            case "rechazada" -> "Solicitud rechazada. El motivo quedó registrado.";
            default -> null;
        };
        if (base == null) return null;
        String estadoCorreo = correo == null ? "" : switch (correo) {
            case "ENVIADA" -> " Avisamos al solicitante por correo.";
            case "ERROR_ENVIO" -> " No pudimos enviar el correo; revisa la configuración SMTP.";
            case "PENDIENTE_CONFIGURACION" -> " El aviso por correo quedó pendiente: falta configurar SMTP.";
            default -> "";
        };
        return base + estadoCorreo;
    }

    private static String mensajeError(String error) {
        if (error == null) return null;
        return switch (error) {
            case "motivo" -> "Escribe el motivo para poder rechazar la solicitud.";
            case "atendida" -> "Esta solicitud ya fue atendida y no se puede decidir de nuevo.";
            case "invalida" -> "La decisión no es válida. Elige aprobar o rechazar.";
            case "noexiste" -> "No encontramos esa solicitud. Puede haber sido eliminada.";
            default -> null;
        };
    }
}
