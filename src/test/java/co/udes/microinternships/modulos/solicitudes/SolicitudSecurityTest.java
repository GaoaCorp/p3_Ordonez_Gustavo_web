package co.udes.microinternships.modulos.solicitudes;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Pruebas de seguridad para el módulo de solicitudes.
 * Examen Final — Módulo 5.
 *
 * A diferencia del Módulo 4, aquí SÍ levantamos el contexto completo
 * de Spring (@SpringBootTest) y simulamos usuarios con @WithMockUser.
 *
 * Ejecutar con:  ./mvnw test -Dtest=SolicitudSecurityTest
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SolicitudSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    // ─────────────────────────────────────────────────────
    // Prueba 1: POST /api/solicitudes sin autenticación → 401 o 403
    // ─────────────────────────────────────────────────────
    @Test
    void crearSolicitud_sinAutenticacion_retorna401o403() throws Exception {
        Map<String, Object> body = new HashMap<>();
        body.put("tipo", "SOPORTE");
        body.put("descripcion", "Necesito ayuda con mi cuenta");

        mockMvc.perform(post("/api/solicitudes")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(result -> {
                    int sc = result.getResponse().getStatus();
                    if (sc != 401 && sc != 403) {
                        throw new AssertionError("Esperado 401 o 403 pero llegó: " + sc);
                    }
                });
    }

    // ─────────────────────────────────────────────────────
    // Prueba 2: POST /api/solicitudes con usuario autenticado sin rol especial → 201 Created
    // ─────────────────────────────────────────────────────
    @Test
    @WithMockUser(username = "user@demo.com", roles = {"USER"})
    void crearSolicitud_conUsuarioAutenticadoSinRolEspecial_retorna201() throws Exception {
        Map<String, Object> body = new HashMap<>();
        body.put("tipo", "SOPORTE");
        body.put("descripcion", "Necesito ayuda con mi cuenta");

        mockMvc.perform(post("/api/solicitudes")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isCreated());
    }

    // ─────────────────────────────────────────────────────
    // Prueba 3: PUT /api/solicitudes/{id}/aprobar con rol USER (sin ADMIN) → 403 Forbidden
    // Debe rechazarse ANTES de ejecutar la lógica de negocio.
    // ─────────────────────────────────────────────────────
    @Test
    @WithMockUser(username = "user@demo.com", roles = {"USER"})
    void aprobarSolicitud_conRolUser_retorna403() throws Exception {
        UUID idCualquiera = UUID.randomUUID();

        mockMvc.perform(put("/api/solicitudes/" + idCualquiera + "/aprobar")
                        .with(csrf())
                        .param("observacion", "Aprobado por admin"))
                .andExpect(status().isForbidden());
    }
}