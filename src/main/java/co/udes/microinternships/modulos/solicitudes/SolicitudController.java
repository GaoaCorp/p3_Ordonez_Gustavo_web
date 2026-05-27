package co.udes.microinternships.modulos.solicitudes;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Endpoints REST del módulo de solicitudes.
 * Examen Final — Módulo 2.
 */
@RestController
@RequestMapping("/api/solicitudes")
public class SolicitudController {

    private final SolicitudService solicitudService;

    public SolicitudController(SolicitudService solicitudService) {
        this.solicitudService = solicitudService;
    }

    /** POST /api/solicitudes — Crea solicitud en estado PENDIENTE. 201. */
    @PostMapping
    public ResponseEntity<SolicitudDtos.SolicitudResponse> radicar(
            @Valid @RequestBody SolicitudDtos.CrearSolicitudRequest body,
            @AuthenticationPrincipal UserDetails user) {

        Solicitud creada = solicitudService.radicar(
                user.getUsername(),
                body.getTipo(),
                body.getDescripcion()
        );
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(SolicitudDtos.SolicitudResponse.from(creada));
    }

    /** GET /api/solicitudes/mis-solicitudes — Solo las del usuario actual. */
    @GetMapping("/mis-solicitudes")
    public List<SolicitudDtos.SolicitudResponse> misSolicitudes(@AuthenticationPrincipal UserDetails user) {
        return solicitudService.misSolicitudes(user.getUsername())
                .stream().map(SolicitudDtos.SolicitudResponse::from).toList();
    }

    /** GET /api/solicitudes — Todas las solicitudes (solo ADMIN). */
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<SolicitudDtos.SolicitudResponse> todas() {
        return solicitudService.todas()
                .stream().map(SolicitudDtos.SolicitudResponse::from).toList();
    }

    /** PUT /api/solicitudes/{id}/aprobar?observacion=... — Solo ADMIN. */
    @PutMapping("/{id}/aprobar")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<SolicitudDtos.SolicitudResponse> aprobar(
            @PathVariable UUID id,
            @RequestParam(value = "observacion", required = false, defaultValue = "") String observacion) {

        Solicitud s = solicitudService.aprobar(id, observacion);
        return ResponseEntity.ok(SolicitudDtos.SolicitudResponse.from(s));
    }

    /** PUT /api/solicitudes/{id}/rechazar?observacion=... — Solo ADMIN. */
    @PutMapping("/{id}/rechazar")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<SolicitudDtos.SolicitudResponse> rechazar(
            @PathVariable UUID id,
            @RequestParam(value = "observacion", required = false, defaultValue = "") String observacion) {

        Solicitud s = solicitudService.rechazar(id, observacion);
        return ResponseEntity.ok(SolicitudDtos.SolicitudResponse.from(s));
    }

    // ─── Manejo de errores ──────────────────────────────

    @ExceptionHandler(SolicitudService.SolicitudNoEncontradaException.class)
    public ResponseEntity<Map<String, String>> handleNotFound(SolicitudService.SolicitudNoEncontradaException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", ex.getMessage()));
    }
}