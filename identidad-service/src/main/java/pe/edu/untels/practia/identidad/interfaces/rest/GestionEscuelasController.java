package pe.edu.untels.practia.identidad.interfaces.rest;
import java.util.*;import org.springframework.http.*;import org.springframework.web.bind.annotation.*;import org.springframework.security.core.annotation.AuthenticationPrincipal;import org.springframework.security.oauth2.jwt.Jwt;import pe.edu.untels.practia.identidad.application.usecase.GestionEscuelasUseCase;
@RestController @RequestMapping("/api/auth/admin/escuelas") public class GestionEscuelasController {
 private final GestionEscuelasUseCase caso;public GestionEscuelasController(GestionEscuelasUseCase c){caso=c;}
 @GetMapping public ResponseEntity<List<GestionEscuelasUseCase.Escuela>> listar(){return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(caso.listar());}
 @PostMapping public ResponseEntity<GestionEscuelasUseCase.Escuela> crear(@AuthenticationPrincipal Jwt jwt,@RequestBody GestionEscuelasUseCase.Alta c){return ResponseEntity.status(201).cacheControl(CacheControl.noStore()).body(caso.crear(UUID.fromString(jwt.getSubject()),c));}
 @PutMapping("/{id}") public ResponseEntity<GestionEscuelasUseCase.Escuela> editar(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID id,@RequestBody GestionEscuelasUseCase.Edicion c){return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(caso.editar(UUID.fromString(jwt.getSubject()),id,c));}
}
