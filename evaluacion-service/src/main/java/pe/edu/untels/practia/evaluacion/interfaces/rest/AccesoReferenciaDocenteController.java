package pe.edu.untels.practia.evaluacion.interfaces.rest;
import java.util.UUID;import org.springframework.web.bind.annotation.*;import org.springframework.http.*;import org.springframework.security.core.annotation.AuthenticationPrincipal;import org.springframework.security.oauth2.jwt.Jwt;import pe.edu.untels.practia.evaluacion.domain.repository.EnvioInformeRepository;import pe.edu.untels.practia.evaluacion.application.usecase.AsignacionException;
@RestController @RequestMapping("/api/evaluacion/docente/expedientes") public class AccesoReferenciaDocenteController {
 private final EnvioInformeRepository envios;public AccesoReferenciaDocenteController(EnvioInformeRepository e){envios=e;}
 @GetMapping("/{id}/referencia-acceso") public ResponseEntity<Void> acceso(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID id){var c=EnvioInformeController.contexto(jwt,"DOCENTE");envios.buscarEntregado(id,c.escuela()).filter(e->e.docenteId().equals(c.actor())).orElseThrow(()->new AsignacionException(404,"EXPEDIENTE_NO_DISPONIBLE","El expediente no está asignado a tu cuenta."));return ResponseEntity.noContent().cacheControl(CacheControl.noStore()).build();}
}
