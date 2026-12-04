package com.yoiner.solicitudes;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SolicitudRepository extends JpaRepository<Solicitud, Long> {
    List<Solicitud> findAllByOrderByFechaSolicitudDesc();
    List<Solicitud> findByEstadoOrderByFechaSolicitudAsc(SolicitudEstado estado);
    List<Solicitud> findByEstadoOrderByFechaSolicitudDesc(SolicitudEstado estado);
    long countByEstado(SolicitudEstado estado);
}
