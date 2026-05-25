package co.udes.microinternships.domain.port.out;

/**
 * Puerto de salida para envío de correos electrónicos.
 * La implementación concreta puede ser JavaMailSender (producción)
 * o un mock por consola (desarrollo).
 */
public interface EmailSenderPort {
    void sendPlain(String to, String subject, String body);
    void sendHtml(String to, String subject, String htmlBody);
}
