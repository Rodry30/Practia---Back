package pe.edu.untels.practia.expedientes.interfaces.rest;
import java.util.*;
import java.nio.charset.StandardCharsets;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import org.springframework.core.io.InputStreamResource;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import pe.edu.untels.practia.expedientes.application.dto.*;
import pe.edu.untels.practia.expedientes.application.usecase.*;
import pe.edu.untels.practia.expedientes.application.port.ArchivoSolicitudPort;
@RestController @RequestMapping("/api/expedientes/comision/expedientes")
public class ComisionExpedientesController {
 private final ConsultarExpedientesComisionUseCase consultar;private final ArchivoSolicitudPort archivos;
 public ComisionExpedientesController(ConsultarExpedientesComisionUseCase c,ArchivoSolicitudPort a){consultar=c;archivos=a;}
 public static ContextoComision contexto(Jwt jwt){try{if(jwt==null||!jwt.getClaimAsStringList("roles").contains("COMISION"))throw new IllegalArgumentException();return new ContextoComision(UUID.fromString(jwt.getSubject()),UUID.fromString(jwt.getClaimAsString("escuela_id")));}catch(IllegalArgumentException|NullPointerException e){throw new SolicitudException(403,"SIN_ACCESO","No tienes acceso a los expedientes de la Comisión.");}}
 @GetMapping public ResponseEntity<ConsultarExpedientesComisionUseCase.Bandeja> listar(@AuthenticationPrincipal Jwt jwt,@RequestParam(defaultValue="0") int pagina,@RequestParam(defaultValue="20") int tamanio){return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(consultar.listar(contexto(jwt),pagina,tamanio));}
 @GetMapping("/{id}") public ResponseEntity<RevisarRequisitosUseCase.Detalle> detalle(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID id){return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(consultar.detalle(contexto(jwt),id));}
 @GetMapping("/{id}/documentos/{documentoId}") public ResponseEntity<InputStreamResource> descargar(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID id,@PathVariable UUID documentoId){var d=consultar.documento(contexto(jwt),id,documentoId);return ResponseEntity.ok().cacheControl(CacheControl.noStore()).contentType(MediaType.APPLICATION_PDF).contentLength(d.tamanio()).header(HttpHeaders.CONTENT_DISPOSITION,ContentDisposition.attachment().filename(d.nombre(),StandardCharsets.UTF_8).build().toString()).header("X-Content-Type-Options","nosniff").body(new InputStreamResource(archivos.abrir(d.archivoRef())));}
}
