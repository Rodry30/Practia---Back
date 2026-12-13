package pe.edu.untels.practia.evaluacion.interfaces.rest;
import java.util.*;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import pe.edu.untels.practia.evaluacion.application.usecase.*;
@RestController @RequestMapping("/api/evaluacion/comision/expedientes/{expedienteId}/asignacion")
public class AsignacionCalificadorController {
 private final AsignarCalificadorUseCase asignar;public AsignacionCalificadorController(AsignarCalificadorUseCase a){asignar=a;}
 public static AsignarCalificadorUseCase.Contexto contexto(Jwt jwt){try{if(jwt==null||!jwt.getClaimAsStringList("roles").contains("COMISION"))throw new IllegalArgumentException();return new AsignarCalificadorUseCase.Contexto(UUID.fromString(jwt.getSubject()),UUID.fromString(jwt.getClaimAsString("escuela_id")));}catch(IllegalArgumentException|NullPointerException e){throw new AsignacionException(403,"SIN_ACCESO","La asignación requiere Comisión con Escuela identificada.");}}
 @GetMapping public ResponseEntity<AsignarCalificadorUseCase.Consulta> consultar(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID expedienteId){return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(asignar.consultar(contexto(jwt),expedienteId,jwt.getTokenValue()));}
 @PostMapping public ResponseEntity<AsignarCalificadorUseCase.Resultado> asignar(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID expedienteId,@RequestBody AsignarCalificadorUseCase.Comando cmd){var result=asignar.ejecutar(contexto(jwt),expedienteId,jwt.getTokenValue(),cmd);return ResponseEntity.status(result.nuevo()?201:200).cacheControl(CacheControl.noStore()).body(result);}
}
