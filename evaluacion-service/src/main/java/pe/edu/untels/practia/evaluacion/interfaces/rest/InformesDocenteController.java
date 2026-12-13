package pe.edu.untels.practia.evaluacion.interfaces.rest;
import java.util.UUID;
import java.nio.charset.StandardCharsets;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import pe.edu.untels.practia.evaluacion.application.usecase.EnviarInformeUseCase;
@RestController @RequestMapping("/api/evaluacion/docente/informes")
public class InformesDocenteController {
 private final EnviarInformeUseCase caso;public InformesDocenteController(EnviarInformeUseCase c){caso=c;}
 @GetMapping public ResponseEntity<EnviarInformeUseCase.Pagina> listar(@AuthenticationPrincipal Jwt jwt,@RequestParam(defaultValue="0") int pagina,@RequestParam(defaultValue="20") int tamanio){return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(caso.listar(EnvioInformeController.contexto(jwt,"DOCENTE"),pagina,tamanio));}
 @GetMapping("/{informeId}/archivo") public ResponseEntity<byte[]> descargar(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID informeId){var a=caso.descargar(EnvioInformeController.contexto(jwt,"DOCENTE"),informeId);return ResponseEntity.ok().cacheControl(CacheControl.noStore()).contentType(MediaType.APPLICATION_PDF).header("X-Content-Type-Options","nosniff").header(HttpHeaders.CONTENT_DISPOSITION,ContentDisposition.attachment().filename(a.nombre(),StandardCharsets.UTF_8).build().toString()).body(a.contenido());}
}
