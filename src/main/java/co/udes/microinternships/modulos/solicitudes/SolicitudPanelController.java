package co.udes.microinternships.modulos.solicitudes;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Controlador MVC para el panel admin de solicitudes.
 * Examen Final — Módulo 3.
 *
 * URL: GET /admin/solicitudes/panel
 * Acceso restringido a usuarios con rol ADMIN.
 */
@Controller
@RequestMapping("/admin/solicitudes")
@PreAuthorize("hasRole('ADMIN')")
public class SolicitudPanelController {

    private final SolicitudService solicitudService;

    public SolicitudPanelController(SolicitudService solicitudService) {
        this.solicitudService = solicitudService;
    }

    @GetMapping("/panel")
    public String panel(Model model) {
        // Indicadores en tiempo real
        model.addAttribute("totalGeneral", solicitudService.contarTotal());
        model.addAttribute("totalPendientes", solicitudService.contarPorEstado(EstadoSolicitud.PENDIENTE));
        model.addAttribute("totalAprobadas", solicitudService.contarPorEstado(EstadoSolicitud.APROBADA));
        model.addAttribute("totalRechazadas", solicitudService.contarPorEstado(EstadoSolicitud.RECHAZADA));

        // Tabla con todas las solicitudes
        model.addAttribute("solicitudes", solicitudService.todas());

        return "admin/solicitudes-panel";
    }
}