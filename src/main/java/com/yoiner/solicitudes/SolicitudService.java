package com.yoiner.solicitudes;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class SolicitudService {
    private final SolicitudRepository repository;
    private final NotificacionService notificaciones;

    public SolicitudService(SolicitudRepository repository, NotificacionService notificaciones) {
        this.repository = repository;
        this.notificaciones = notificaciones;
    }

    public List<Solicitud> pendientes() { return repository.findByEstadoOrderByFechaSolicitudAsc(SolicitudEstado.PENDIENTE); }
    public List<Solicitud> porEstado(SolicitudEstado estado) { return repository.findByEstadoOrderByFechaSolicitudDesc(estado); }
    public List<Solicitud> todas() { return repository.findAllByOrderByFechaSolicitudDesc(); }
    public long contar(SolicitudEstado estado) { return repository.countByEstado(estado); }
    public Solicitud buscar(long id) { return repository.findById(id).orElseThrow(() -> new NoSuchElementException("No se encontró la solicitud.")); }

    @Transactional
    public String decidir(long id, SolicitudEstado decision, String administrador, String motivo) {
        Solicitud solicitud = buscar(id);
        solicitud.decidir(decision, administrador, motivo);
        return notificaciones.notificar(solicitud);
    }
}
