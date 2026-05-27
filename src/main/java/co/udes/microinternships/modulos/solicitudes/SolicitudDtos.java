package co.udes.microinternships.modulos.solicitudes;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.UUID;

public class SolicitudDtos {

    private SolicitudDtos() { /* utility */ }

    /** Request para crear una solicitud (POST /api/solicitudes). */
    public static class CrearSolicitudRequest {

        @NotNull(message = "El tipo es obligatorio")
        private TipoSolicitud tipo;

        @NotBlank(message = "La descripción es obligatoria")
        private String descripcion;

        public TipoSolicitud getTipo() { return tipo; }
        public void setTipo(TipoSolicitud tipo) { this.tipo = tipo; }
        public String getDescripcion() { return descripcion; }
        public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    }

    /** Response que devuelve la API. */
    public static class SolicitudResponse {
        public UUID id;
        public String solicitante;
        public TipoSolicitud tipo;
        public String descripcion;
        public EstadoSolicitud estado;
        public String observacion;
        public LocalDateTime fechaCreacion;
        public LocalDateTime fechaResolucion;

        public static SolicitudResponse from(Solicitud s) {
            SolicitudResponse r = new SolicitudResponse();
            r.id = s.getId();
            r.solicitante = s.getSolicitanteEmail();
            r.tipo = s.getTipo();
            r.descripcion = s.getDescripcion();
            r.estado = s.getEstado();
            r.observacion = s.getObservacion();
            r.fechaCreacion = s.getFechaCreacion();
            r.fechaResolucion = s.getFechaResolucion();
            return r;
        }
    }
}