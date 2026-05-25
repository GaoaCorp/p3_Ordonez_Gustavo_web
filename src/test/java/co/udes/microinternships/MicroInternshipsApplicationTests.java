package co.udes.microinternships;

import org.springframework.boot.test.context.SpringBootTest;

/**
 * Verifica que el contexto de Spring se levanta correctamente
 * con el perfil dev (H2 + datos seed). Es el smoke test mínimo.
 */
@SpringBootTest
class MicroInternshipsApplicationTests {

    @org.junit.jupiter.api.Test
    void contextLoads() {
        // si Spring no puede arrancar la app, este test falla
    }
}
