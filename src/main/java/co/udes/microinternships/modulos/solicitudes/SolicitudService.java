package co.udes.microinternships.modulos.solicitudes;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Servicio del módulo de solicitudes.
 */
@Service
public class SolicitudService {

    private final SolicitudRepository solicitudRepository;

    public SolicitudService(SolicitudRepository solicitudRepository) {
        this.solicitudRepository = solicitudRepository;
    }

    /** Radica una nueva solicitud. Estado inicial PENDIENTE (forzado). */
    @Transactional
    public Solicitud radicar(String solicitanteEmail, TipoSolicitud tipo, String descripcion) {
        Solicitud s = new Solicitud();
        s.setSolicitanteEmail(solicitanteEmail);
        s.setTipo(tipo);
        s.setDescripcion(descripcion);
        s.setEstado(EstadoSolicitud.PENDIENTE);
        return solicitudRepository.save(s);
    }

    @Transactional(readOnly = true)
    public List<Solicitud> misSolicitudes(String solicitanteEmail) {
        return solicitudRepository.findBySolicitanteEmailOrderByFechaCreacionDesc(solicitanteEmail);
    }

    @Transactional(readOnly = true)
    public List<Solicitud> todas() {
        return solicitudRepository.findAll();
    }

    @Transactional
    public Solicitud aprobar(UUID id, String observacion) {
        Solicitud s = solicitudRepository.findById(id)
                .orElseThrow(() -> new SolicitudNoEncontradaException(id));
        s.setEstado(EstadoSolicitud.APROBADA);
        s.setObservacion(observacion);
        s.setFechaResolucion(LocalDateTime.now());
        return solicitudRepository.save(s);
    }

    @Transactional
    public Solicitud rechazar(UUID id, String observacion) {
        Solicitud s = solicitudRepository.findById(id)
                .orElseThrow(() -> new SolicitudNoEncontradaException(id));
        s.setEstado(EstadoSolicitud.RECHAZADA);
        s.setObservacion(observacion);
        s.setFechaResolucion(LocalDateTime.now());
        return solicitudRepository.save(s);
    }

    // ─── Estadísticas para el panel admin (Módulo 3) ─────
    @Transactional(readOnly = true)
    public long contarTotal() { return solicitudRepository.count(); }

    @Transactional(readOnly = true)
    public long contarPorEstado(EstadoSolicitud estado) {
        return solicitudRepository.countByEstado(estado);
    }

    // ─── Excepción específica del módulo ────────────────
    public static class SolicitudNoEncontradaException extends RuntimeException {
        public SolicitudNoEncontradaException(UUID id) {
            super("Solicitud no encontrada: " + id);
        }
    }
}