package co.udes.microinternships.modulos.mensajes;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Endpoints REST del módulo de mensajes internos.
 * Examen Final — Módulo 1.
 */
@RestController
@RequestMapping("/api/mensajes")
public class MensajeController {

    private final MensajeService mensajeService;

    public MensajeController(MensajeService mensajeService) {
        this.mensajeService = mensajeService;
    }

    /** POST /api/mensajes — Crea un mensaje. 201 si todo OK. */
    @PostMapping
    public ResponseEntity<MensajeDtos.MensajeResponse> enviar(
            @Valid @RequestBody MensajeDtos.CrearMensajeRequest body,
            @AuthenticationPrincipal UserDetails user) {

        Mensaje creado = mensajeService.enviar(
                user.getUsername(),
                body.getDestinatario(),
                body.getAsunto(),
                body.getContenido()
        );
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(MensajeDtos.MensajeResponse.from(creado));
    }

    /** GET /api/mensajes/bandeja-entrada — Mensajes recibidos por el usuario actual. */
    @GetMapping("/bandeja-entrada")
    public List<MensajeDtos.MensajeResponse> bandejaEntrada(@AuthenticationPrincipal UserDetails user) {
        return mensajeService.bandejaEntrada(user.getUsername())
                .stream().map(MensajeDtos.MensajeResponse::from).toList();
    }

    /** GET /api/mensajes/enviados — Mensajes enviados por el usuario actual. */
    @GetMapping("/enviados")
    public List<MensajeDtos.MensajeResponse> enviados(@AuthenticationPrincipal UserDetails user) {
        return mensajeService.enviados(user.getUsername())
                .stream().map(MensajeDtos.MensajeResponse::from).toList();
    }

    /** PUT /api/mensajes/{id}/leer — Marca mensaje como leído. 200 si OK, 404 si no existe. */
    @PutMapping("/{id}/leer")
    public ResponseEntity<Void> marcarLeido(@PathVariable("id") UUID id,
                                            @AuthenticationPrincipal UserDetails user) {
        mensajeService.marcarComoLeido(id, user.getUsername());
        return ResponseEntity.ok().build();
    }

    /** GET /api/mensajes/no-leidos/count — Cantidad de no leídos del usuario actual. */
    @GetMapping("/no-leidos/count")
    public Map<String, Long> contarNoLeidos(@AuthenticationPrincipal UserDetails user) {
        return Map.of("count", mensajeService.contarNoLeidos(user.getUsername()));
    }

    // ─── Manejo de errores propio del módulo ────────────

    @ExceptionHandler(MensajeService.MensajeNoEncontradoException.class)
    public ResponseEntity<Map<String, String>> handleNotFound(MensajeService.MensajeNoEncontradoException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(MensajeService.DestinatarioNoEncontradoException.class)
    public ResponseEntity<Map<String, String>> handleDestNotFound(MensajeService.DestinatarioNoEncontradoException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(MensajeService.NoEsReceptorException.class)
    public ResponseEntity<Map<String, String>> handleNoReceptor(MensajeService.NoEsReceptorException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", ex.getMessage()));
    }
}