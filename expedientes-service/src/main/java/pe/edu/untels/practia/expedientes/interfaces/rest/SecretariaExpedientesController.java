package pe.edu.untels.practia.expedientes.interfaces.rest;
import java.util.*;
import java.nio.charset.StandardCharsets;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.http.*;
import org.springframework.core.io.InputStreamResource;
import pe.edu.untels.practia.expedientes.application.dto.*;
import pe.edu.untels.practia.expedientes.application.usecase.*;
import pe.edu.untels.practia.expedientes.application.port.ArchivoSolicitudPort;
import pe.edu.untels.practia.expedientes.domain.repository.SolicitudRepository;
@RestController @RequestMapping("/api/expedientes/secretaria/expedientes")
public class SecretariaExpedientesController {
 private final DerivarExpedienteUseCase derivar;private final RevisarRequisitosUseCase revisar;private final SolicitudRepository solicitudes;private final ArchivoSolicitudPort archivos;
 public SecretariaExpedientesController(RevisarRequisitosUseCase revisar,SolicitudRepository solicitudes,ArchivoSolicitudPort archivos,DerivarExpedienteUseCase derivar){this.derivar=derivar;this.revisar=revisar;this.solicitudes=solicitudes;this.archivos=archivos;}
 public static ContextoSecretaria contexto(Jwt jwt){try{
  if(jwt==null||!jwt.getClaimAsStringList("roles").contains("SECRETARIA"))throw new IllegalArgumentException();
  return new ContextoSecretaria(UUID.fromString(jwt.getSubject()),UUID.fromString(jwt.getClaimAsString("escuela_id")));
 }catch(IllegalArgumentException|NullPointerException e){throw new SolicitudException(403,"SIN_ACCESO","No tienes acceso a la revisión administrativa.");}}
 @GetMapping public ResponseEntity<RevisarRequisitosUseCase.Bandeja> listar(@AuthenticationPrincipal Jwt jwt,@RequestParam(defaultValue="PRESENTADO") String estado,@RequestParam(defaultValue="0") int pagina,@RequestParam(defaultValue="20") int tamanio){return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(revisar.listar(contexto(jwt),estado,pagina,tamanio));}
 @GetMapping("/{id}") public ResponseEntity<RevisarRequisitosUseCase.Detalle> detalle(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID id){return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(revisar.detalle(contexto(jwt),id));}
 @PostMapping("/{id}/revision") public ResponseEntity<RevisarRequisitosUseCase.Resultado> revisar(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID id,@RequestBody RevisarRequisitosUseCase.Comando cmd){var result=revisar.ejecutar(contexto(jwt),id,cmd);return ResponseEntity.status(result.nuevo()?201:200).cacheControl(CacheControl.noStore()).body(result);}
 @PostMapping("/{id}/derivacion") public ResponseEntity<DerivarExpedienteUseCase.Resultado> derivar(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID id,@RequestBody DerivarExpedienteUseCase.Comando cmd){var result=derivar.ejecutar(contexto(jwt),id,cmd);return ResponseEntity.status(result.nuevo()?201:200).cacheControl(CacheControl.noStore()).body(result);}
 @GetMapping("/{id}/documentos/{documentoId}") public ResponseEntity<InputStreamResource> descargar(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID id,@PathVariable UUID documentoId){
  var c=contexto(jwt);var s=solicitudes.porEscuela(id,c.escuelaId()).orElseThrow(()->new SolicitudException(404,"EXPEDIENTE_NO_DISPONIBLE","El expediente no está disponible."));
  var doc=s.documentos().stream().filter(d->d.id().equals(documentoId)).findFirst().orElseThrow(()->new SolicitudException(404,"DOCUMENTO_NO_DISPONIBLE","El documento no está disponible."));
  return ResponseEntity.ok().cacheControl(CacheControl.noStore()).contentType(MediaType.APPLICATION_PDF).contentLength(doc.tamanio()).header(HttpHeaders.CONTENT_DISPOSITION,ContentDisposition.attachment().filename(doc.nombre(),StandardCharsets.UTF_8).build().toString()).header("X-Content-Type-Options","nosniff").body(new InputStreamResource(archivos.abrir(doc.archivoRef())));
 }
}
