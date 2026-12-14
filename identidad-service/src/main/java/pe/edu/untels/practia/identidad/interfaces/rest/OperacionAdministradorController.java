package pe.edu.untels.practia.identidad.interfaces.rest;
import java.util.*;import org.springframework.http.*;import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;import org.springframework.security.oauth2.jwt.Jwt;
import pe.edu.untels.practia.identidad.application.usecase.OperarComoAdministradorUseCase;
@RestController @RequestMapping("/api/auth/admin/operadores")
public class OperacionAdministradorController {
 private final OperarComoAdministradorUseCase caso;public OperacionAdministradorController(OperarComoAdministradorUseCase c){caso=c;}
 @GetMapping public ResponseEntity<OperarComoAdministradorUseCase.Pagina> listar(@RequestParam(defaultValue="") String busqueda,@RequestParam(defaultValue="") String rol,@RequestParam(defaultValue="0") int pagina,@RequestParam(defaultValue="20") int tamanio){return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(caso.listar(busqueda,rol,pagina,tamanio));}
 @PostMapping("/{id}") public ResponseEntity<Map<String,Object>> operar(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID id){return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(caso.ejecutar(jwt,id));}
}
