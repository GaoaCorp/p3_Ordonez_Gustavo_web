package co.udes.microinternships.infrastructure.email;

import co.udes.microinternships.domain.port.out.EmailSenderPort;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

/**
 * Implementación real de EmailSenderPort usando JavaMailSender.
 *
 * Solo se activa cuando `app.mail.enabled=true`. En el perfil 'dev'
 * la propiedad está en false y se usa LoggingEmailSenderAdapter.
 *
 * Los envíos se ejecutan de forma asíncrona para no bloquear el thread
 * del request (la sesión web sigue siendo responsiva aunque el SMTP
 * tarde unos segundos).
 */
@Component
@ConditionalOnProperty(name = "app.mail.enabled", havingValue = "true")
public class EmailSenderAdapter implements EmailSenderPort {

    private static final Logger log = LoggerFactory.getLogger(EmailSenderAdapter.class);

    private final JavaMailSender mailSender;
    private final String from;
    private final String fromName;

    public EmailSenderAdapter(JavaMailSender mailSender,
                              @Value("${app.mail.from}") String from,
                              @Value("${app.mail.from-name}") String fromName) {
        this.mailSender = mailSender;
        this.from = from;
        this.fromName = fromName;
    }

    @Override
    @Async
    public void sendPlain(String to, String subject, String body) {
        try {
            SimpleMailMessage msg = new SimpleMailMessage();
            msg.setFrom(from);
            msg.setTo(to);
            msg.setSubject(subject);
            msg.setText(body);
            mailSender.send(msg);
            log.info("Email enviado a {} ({})", to, subject);
        } catch (Exception ex) {
            log.error("Error enviando email a {}: {}", to, ex.getMessage());
        }
    }

    @Override
    @Async
    public void sendHtml(String to, String subject, String htmlBody) {
        try {
            MimeMessage mime = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mime, true, StandardCharsets.UTF_8.name());
            helper.setFrom(from, fromName);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlBody, true);
            mailSender.send(mime);
            log.info("Email HTML enviado a {} ({})", to, subject);
        } catch (MessagingException | java.io.UnsupportedEncodingException ex) {
            log.error("Error enviando email HTML a {}: {}", to, ex.getMessage());
        }
    }
}
