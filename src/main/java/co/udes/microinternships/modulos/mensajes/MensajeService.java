package co.udes.microinternships.modulos.mensajes;

import co.udes.microinternships.domain.port.out.UserRepositoryPort;
import co.udes.microinternships.domain.vo.Email;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Servicio del módulo de mensajes.
 * Valida que el destinatario exista como usuario registrado
 * y aplica las reglas de negocio.
 */
@Service
public class MensajeService {

    private final MensajeRepository mensajeRepository;
    private final UserRepositoryPort userRepository;

    public MensajeService(MensajeRepository mensajeRepository,
                          UserRepositoryPort userRepository) {
        this.mensajeRepository = mensajeRepository;
        this.userRepository = userRepository;
    }

    /** Crea un mensaje. Valida que el destinatario exista en la BD. */
    @Transactional
    public Mensaje enviar(String emisorEmail, String destinatarioEmail,
                          String asunto, String contenido) {
        // Verificar que el destinatario existe
        if (!userRepository.existsByEmail(Email.of(destinatarioEmail))) {
            throw new DestinatarioNoEncontradoException(destinatarioEmail);
        }
        Mensaje m = new Mensaje();
        m.setEmisorEmail(emisorEmail);
        m.setReceptorEmail(destinatarioEmail);
        m.setAsunto(asunto);
        m.setContenido(contenido);
        m.setLeido(false);
        return mensajeRepository.save(m);
    }

    @Transactional(readOnly = true)
    public List<Mensaje> bandejaEntrada(String usuarioEmail) {
        return mensajeRepository.findByReceptorEmailOrderByFechaEnvioDesc(usuarioEmail);
    }

    @Transactional(readOnly = true)
    public List<Mensaje> enviados(String usuarioEmail) {
        return mensajeRepository.findByEmisorEmailOrderByFechaEnvioDesc(usuarioEmail);
    }

    /**
     * Marca un mensaje como leído.
     * Solo el receptor puede marcarlo. Si el ID no existe → 404.
     * Si el usuario actual no es el receptor → 403.
     */
    @Transactional
    public void marcarComoLeido(UUID mensajeId, String usuarioEmail) {
        Mensaje m = mensajeRepository.findById(mensajeId)
                .orElseThrow(() -> new MensajeNoEncontradoException(mensajeId));
        if (!m.getReceptorEmail().equalsIgnoreCase(usuarioEmail)) {
            throw new NoEsReceptorException();
        }
        m.setLeido(true);
        mensajeRepository.save(m);
    }

    @Transactional(readOnly = true)
    public long contarNoLeidos(String usuarioEmail) {
        return mensajeRepository.countByReceptorEmailAndLeidoFalse(usuarioEmail);
    }

    // ─── Excepciones específicas del módulo ─────────────
    public static class MensajeNoEncontradoException extends RuntimeException {
        public MensajeNoEncontradoException(UUID id) {
            super("Mensaje no encontrado: " + id);
        }
    }

    public static class DestinatarioNoEncontradoException extends RuntimeException {
        public DestinatarioNoEncontradoException(String email) {
            super("Destinatario no encontrado: " + email);
        }
    }

    public static class NoEsReceptorException extends RuntimeException {
        public NoEsReceptorException() {
            super("Solo el receptor puede marcar el mensaje como leído");
        }
    }
}