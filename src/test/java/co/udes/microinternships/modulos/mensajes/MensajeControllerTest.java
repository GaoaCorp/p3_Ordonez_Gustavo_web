package co.udes.microinternships.modulos.mensajes;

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

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Pruebas de controlador para MensajeController.
 * Examen Final — Módulo 4.
 *
 * Ejecutar con: ./mvnw test -Dtest=MensajeControllerTest
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class MensajeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    // Prueba 1: GET /api/mensajes/bandeja-entrada con usuario autenticado → 200 OK
    @Test
    @WithMockUser(username = "admin@demo.com", roles = {"ADMIN"})
    void bandejaEntrada_conUsuarioAutenticado_retorna200() throws Exception {
        mockMvc.perform(get("/api/mensajes/bandeja-entrada"))
                .andExpect(status().isOk());
    }

    // Prueba 2: GET /api/mensajes/bandeja-entrada sin autenticación → 401 o 403
    @Test
    void bandejaEntrada_sinAutenticacion_retorna401o403() throws Exception {
        mockMvc.perform(get("/api/mensajes/bandeja-entrada"))
                .andExpect(result -> {
                    int sc = result.getResponse().getStatus();
                    if (sc != 401 && sc != 403) {
                        throw new AssertionError("Esperado 401 o 403 pero llegó: " + sc);
                    }
                });
    }

    // Prueba 3: POST /api/mensajes con cuerpo vacío → 400 Bad Request
    @Test
    @WithMockUser(username = "admin@demo.com", roles = {"ADMIN"})
    void crearMensaje_conCuerpoInvalido_retorna400() throws Exception {
        Map<String, String> bodyVacio = new HashMap<>();

        mockMvc.perform(post("/api/mensajes")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(bodyVacio)))
                .andExpect(status().isBadRequest());
    }
}