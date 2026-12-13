package pe.edu.untels.practia.identidad.interfaces.rest;
import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
@RestController @RequestMapping("/api/auth/docentes")
public class DocentesController {
 private final JdbcTemplate jdbc;public DocentesController(JdbcTemplate jdbc){this.jdbc=jdbc;}
 public record Docente(UUID id,String nombre,UUID escuelaId) {}
 public record Pagina(List<Docente> docentes,int pagina,int tamanio,boolean hayMas) {}
 static UUID escuela(Jwt jwt){try{if(jwt==null||!jwt.getClaimAsStringList("roles").contains("COMISION"))throw new IllegalArgumentException();return UUID.fromString(jwt.getClaimAsString("escuela_id"));}catch(IllegalArgumentException|NullPointerException e){throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Sin acceso al directorio de docentes.");}}
 @GetMapping public ResponseEntity<Pagina> listar(@AuthenticationPrincipal Jwt jwt,@RequestParam(defaultValue="") String busqueda,@RequestParam(defaultValue="0") int pagina,@RequestParam(defaultValue="20") int tamanio){UUID escuela=escuela(jwt);if(busqueda.length()>80||pagina<0||pagina>10000||tamanio<1||tamanio>50)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Filtro inválido.");
  var rows=jdbc.query("SELECT id,nombre,escuela_id FROM usuario WHERE escuela_id=? AND rol='DOCENTE' AND activo AND position(lower(?) in lower(nombre))>0 ORDER BY nombre,id LIMIT ? OFFSET ?",(r,n)->new Docente(r.getObject("id",UUID.class),r.getString("nombre"),r.getObject("escuela_id",UUID.class)),escuela,busqueda.trim(),tamanio+1,pagina*tamanio);
  return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(new Pagina(rows.stream().limit(tamanio).toList(),pagina,tamanio,rows.size()>tamanio));}
 @GetMapping("/{id}") public ResponseEntity<Docente> consultar(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID id){return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(jdbc.query("SELECT id,nombre,escuela_id FROM usuario WHERE id=? AND escuela_id=? AND rol='DOCENTE' AND activo",(r,n)->new Docente(r.getObject("id",UUID.class),r.getString("nombre"),r.getObject("escuela_id",UUID.class)),id,escuela(jwt)).stream().findFirst().orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Docente no disponible.")));}
}
