package pe.edu.untels.practia.evaluacion.interfaces.rest;
import java.util.UUID;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import pe.edu.untels.practia.evaluacion.application.usecase.*;
@RestController public class RevisionInformeController {
 private final RevisarInformeUseCase caso;public RevisionInformeController(RevisarInformeUseCase c){caso=c;}
 private RevisarInformeUseCase.Contexto ctx(Jwt jwt,String rol){var c=EnvioInformeController.contexto(jwt,rol);return new RevisarInformeUseCase.Contexto(c.actor(),c.escuela());}
 @GetMapping("/api/evaluacion/docente/informes/{id}/revision") public ResponseEntity<RevisarInformeUseCase.Consulta> docente(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID id){return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(caso.consultarDocente(ctx(jwt,"DOCENTE"),id));}
 @GetMapping("/api/evaluacion/comision/expedientes/{id}/revision") public ResponseEntity<RevisarInformeUseCase.Consulta> comision(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID id){return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(caso.consultarComision(ctx(jwt,"COMISION"),id));}
 @PostMapping(value="/api/evaluacion/docente/informes/{id}/revision",consumes=MediaType.MULTIPART_FORM_DATA_VALUE)
 public ResponseEntity<RevisarInformeUseCase.Resultado> registrar(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID id,@RequestPart("datos") RevisarInformeUseCase.Comando cmd,@RequestPart("archivo") MultipartFile archivo){
  var contexto=ctx(jwt,"DOCENTE");if(archivo.getSize()>EnviarInformeUseCase.MAX_BYTES)throw new AsignacionException(413,"PDF_EXCESIVO","El PDF puede ocupar hasta 10 MB.");
  try{var r=caso.ejecutar(contexto,id,cmd,archivo.getOriginalFilename(),archivo.getBytes());return ResponseEntity.status(r.nuevo()?201:200).cacheControl(CacheControl.noStore()).body(r);}catch(IOException e){throw new AsignacionException(503,"PDF_NO_DISPONIBLE","No pudimos leer el PDF adjunto. Reintenta la misma revisión.");}}
 private ResponseEntity<byte[]> archivo(RevisarInformeUseCase.Archivo a){return ResponseEntity.ok().cacheControl(CacheControl.noStore()).contentType(MediaType.APPLICATION_PDF).header("X-Content-Type-Options","nosniff").header(HttpHeaders.CONTENT_DISPOSITION,ContentDisposition.attachment().filename(a.nombre(),StandardCharsets.UTF_8).build().toString()).body(a.contenido());}
 @GetMapping("/api/evaluacion/docente/informes/{id}/revision/archivo") public ResponseEntity<byte[]> descargarDocente(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID id){return archivo(caso.descargarDocente(ctx(jwt,"DOCENTE"),id));}
 @GetMapping("/api/evaluacion/comision/expedientes/{id}/revision/archivo") public ResponseEntity<byte[]> descargarComision(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID id){return archivo(caso.descargarComision(ctx(jwt,"COMISION"),id));}
}
