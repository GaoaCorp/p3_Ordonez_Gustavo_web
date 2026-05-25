package co.udes.microinternships.infrastructure.email;

import co.udes.microinternships.domain.port.out.EmailSenderPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * Implementación "fake" para desarrollo: en vez de enviar correo real,
 * imprime el mensaje en la consola.
 *
 * Se activa cuando `app.mail.enabled` es false o no está definido,
 * lo cual ocurre por defecto en el perfil 'dev'.
 */
@Component
@ConditionalOnProperty(name = "app.mail.enabled", havingValue = "false", matchIfMissing = true)
public class LoggingEmailSenderAdapter implements EmailSenderPort {

    private static final Logger log = LoggerFactory.getLogger(LoggingEmailSenderAdapter.class);

    @Override
    public void sendPlain(String to, String subject, String body) {
        log.info("""
                
                ╔══════════════════════ EMAIL (dev mode) ══════════════════════╗
                  Para:    {}
                  Asunto:  {}
                  Cuerpo:
                  {}
                ╚══════════════════════════════════════════════════════════════╝
                """, to, subject, body);
    }

    @Override
    public void sendHtml(String to, String subject, String htmlBody) {
        log.info("""
                
                ╔════════════════════ EMAIL HTML (dev mode) ═══════════════════╗
                  Para:    {}
                  Asunto:  {}
                  HTML:    (omitido, {} chars)
                ╚══════════════════════════════════════════════════════════════╝
                """, to, subject, htmlBody.length());
    }
}
