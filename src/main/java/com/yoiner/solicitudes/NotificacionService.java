package com.yoiner.solicitudes;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class NotificacionService {
    private final NotificacionRepository repository;
    private final ObjectProvider<JavaMailSender> mailSender;

    public NotificacionService(NotificacionRepository repository, ObjectProvider<JavaMailSender> mailSender) {
        this.repository = repository;
        this.mailSender = mailSender;
    }

    public String notificar(Solicitud solicitud) {
        String decision = solicitud.getEstado() == SolicitudEstado.APROBADA ? "aprobada" : "rechazada";
        String asunto = "Actualización de tu solicitud " + solicitud.getTipo();
        String mensaje = "Hola " + solicitud.getSolicitante() + ",\n\nTu solicitud de " + solicitud.getTipo()
                + " fue " + decision + ".";
        if (solicitud.getMotivo() != null) mensaje += "\n\nMotivo: " + solicitud.getMotivo();
        mensaje += "\n\nEquipo de gestión";

        JavaMailSender sender = mailSender.getIfAvailable();
        Notificacion registro = new Notificacion(solicitud.getCorreo(), asunto, mensaje,
                sender == null ? "PENDIENTE_CONFIGURACION" : "PENDIENTE_ENVIO");
        repository.save(registro);
        if (sender == null) return registro.getEstado();

        try {
            SimpleMailMessage email = new SimpleMailMessage();
            email.setTo(solicitud.getCorreo());
            email.setSubject(asunto);
            email.setText(mensaje);
            sender.send(email);
            registro.marcar("ENVIADA");
        } catch (RuntimeException ex) {
            registro.marcar("ERROR_ENVIO");
        }
        return registro.getEstado();
    }
}
