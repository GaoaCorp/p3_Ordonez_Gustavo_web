package co.udes.microinternships.modulos.solicitudes;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SolicitudRepository extends JpaRepository<Solicitud, UUID> {

    List<Solicitud> findBySolicitanteEmailOrderByFechaCreacionDesc(String solicitanteEmail);

    long countByEstado(EstadoSolicitud estado);
}