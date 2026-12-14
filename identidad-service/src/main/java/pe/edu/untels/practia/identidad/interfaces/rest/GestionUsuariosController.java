package pe.edu.untels.practia.identidad.interfaces.rest;
import java.util.*;import org.springframework.http.*;import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;import org.springframework.security.oauth2.jwt.Jwt;
import pe.edu.untels.practia.identidad.application.usecase.GestionUsuariosUseCase;
import pe.edu.untels.practia.identidad.application.port.GestionUsuariosPort;
@RestController @RequestMapping("/api/auth/admin")
public class GestionUsuariosController {
 private final GestionUsuariosUseCase caso;public GestionUsuariosController(GestionUsuariosUseCase c){caso=c;}
 @GetMapping("/escuelas") public ResponseEntity<List<GestionUsuariosPort.Escuela>> escuelas(){return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(caso.escuelas());}
 @GetMapping("/usuarios") public ResponseEntity<GestionUsuariosUseCase.Pagina> listar(@RequestParam(defaultValue="") String busqueda,@RequestParam(defaultValue="") String rol,@RequestParam(defaultValue="0") int pagina,@RequestParam(defaultValue="20") int tamanio){return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(caso.listar(busqueda,rol,pagina,tamanio));}
 @PostMapping("/usuarios") public ResponseEntity<GestionUsuariosUseCase.Resultado> crear(@AuthenticationPrincipal Jwt jwt,@RequestBody GestionUsuariosUseCase.Alta cmd){var r=caso.crear(UUID.fromString(jwt.getSubject()),cmd);return ResponseEntity.status(r.nuevo()?201:200).cacheControl(CacheControl.noStore()).body(r);}
 @PutMapping("/usuarios/{id}") public ResponseEntity<GestionUsuariosUseCase.Usuario> editar(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID id,@RequestBody GestionUsuariosUseCase.Edicion cmd){return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(caso.editar(UUID.fromString(jwt.getSubject()),id,cmd));}
}
