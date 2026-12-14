package pe.edu.untels.practia.asistenciaia.interfaces.rest;
import java.util.*;import org.springframework.http.*;import org.springframework.web.bind.annotation.*;import org.springframework.security.core.annotation.AuthenticationPrincipal;import org.springframework.security.oauth2.jwt.Jwt;
import pe.edu.untels.practia.asistenciaia.application.usecase.AnalisisIaService;
@RestController @RequestMapping("/api/asistencia-ia/docente") public class AnalisisIaController {
 private final AnalisisIaService caso;public AnalisisIaController(AnalisisIaService c){caso=c;}
 private AnalisisIaService.Contexto ctx(Jwt j){return new AnalisisIaService.Contexto(UUID.fromString(j.getSubject()),UUID.fromString(j.getClaimAsString("escuela_id")),j.getTokenValue());}
 @GetMapping("/configuracion") public ResponseEntity<AnalisisIaService.Configuracion> config(){return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(caso.configuracion());}
 @GetMapping("/informes/{id}") public ResponseEntity<List<AnalisisIaService.Analisis>> listar(@AuthenticationPrincipal Jwt j,@PathVariable UUID id){return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(caso.listar(ctx(j),id));}
 @GetMapping("/analisis/{id}") public ResponseEntity<AnalisisIaService.Analisis> consultar(@AuthenticationPrincipal Jwt j,@PathVariable UUID id){return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(caso.consultar(ctx(j),id));}
 @PostMapping("/analisis") public ResponseEntity<AnalisisIaService.Analisis> solicitar(@AuthenticationPrincipal Jwt j,@RequestBody AnalisisIaService.Comando cmd){return ResponseEntity.accepted().cacheControl(CacheControl.noStore()).body(caso.solicitar(ctx(j),cmd));}
 @PostMapping("/analisis/{id}/reintento") public ResponseEntity<AnalisisIaService.Analisis> reintentar(@AuthenticationPrincipal Jwt j,@PathVariable UUID id){return ResponseEntity.accepted().cacheControl(CacheControl.noStore()).body(caso.reintentar(ctx(j),id));}
}
