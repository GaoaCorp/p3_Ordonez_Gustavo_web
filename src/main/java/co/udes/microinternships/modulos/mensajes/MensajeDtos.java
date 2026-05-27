package co.udes.microinternships.modulos.mensajes;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTOs del módulo de mensajes. Todos en un solo archivo
 * para mantener el paquete compacto.
 */
public class MensajeDtos {

    private MensajeDtos() { /* utility */ }

    /** Request para crear un mensaje (POST /api/mensajes). */
    public static class CrearMensajeRequest {

        @NotBlank(message = "El destinatario es obligatorio")
        @Email(message = "El destinatario debe ser un email válido")
        private String destinatario;

        @NotBlank(message = "El asunto es obligatorio")
        @Size(max = 200)
        private String asunto;

        @NotBlank(message = "El contenido es obligatorio")
        private String contenido;

        public String getDestinatario() { return destinatario; }
        public void setDestinatario(String destinatario) { this.destinatario = destinatario; }
        public String getAsunto() { return asunto; }
        public void setAsunto(String asunto) { this.asunto = asunto; }
        public String getContenido() { return contenido; }
        public void setContenido(String contenido) { this.contenido = contenido; }
    }

    /** Response que devuelve la API para un mensaje. */
    public static class MensajeResponse {
        public UUID id;
        public String emisor;
        public String receptor;
        public String asunto;
        public String contenido;
        public boolean leido;
        public LocalDateTime fechaEnvio;

        public static MensajeResponse from(Mensaje m) {
            MensajeResponse r = new MensajeResponse();
            r.id = m.getId();
            r.emisor = m.getEmisorEmail();
            r.receptor = m.getReceptorEmail();
            r.asunto = m.getAsunto();
            r.contenido = m.getContenido();
            r.leido = m.isLeido();
            r.fechaEnvio = m.getFechaEnvio();
            return r;
        }
    }
}