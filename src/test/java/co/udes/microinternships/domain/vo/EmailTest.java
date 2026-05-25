package co.udes.microinternships.domain.vo;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EmailTest {

    @Test
    void crea_email_valido_y_lo_normaliza_a_minusculas() {
        Email e = Email.of("Juan.Perez@UDES.edu.co");
        assertEquals("juan.perez@udes.edu.co", e.value());
    }

    @Test
    void rechaza_email_invalido() {
        assertThrows(IllegalArgumentException.class, () -> Email.of("no-es-un-email"));
        assertThrows(IllegalArgumentException.class, () -> Email.of(""));
        assertThrows(IllegalArgumentException.class, () -> Email.of(null));
    }
}
