package pe.edu.untels.practia.expedientes.interfaces.rest;
import java.util.UUID;
import java.nio.charset.StandardCharsets;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import pe.edu.untels.practia.expedientes.application.dto.*;
import pe.edu.untels.practia.expedientes.application.usecase.*;
import static pe.edu.untels.practia.expedientes.application.usecase.ConsultaCatalogoException.Tipo.*;
@RestController @RequestMapping("/api/expedientes/requisitos")
public class RequisitosController {
    private final ConsultarRequisitosUseCase consultar;private final DescargarFormatoUseCase descargar;
    public RequisitosController(ConsultarRequisitosUseCase consultar,DescargarFormatoUseCase descargar) {this.consultar=consultar;this.descargar=descargar;}
    private ContextoEstudiante contexto(Jwt jwt) {
        try {
            if(jwt==null||!jwt.getClaimAsStringList("roles").contains("ESTUDIANTE"))throw new IllegalArgumentException();
            return new ContextoEstudiante(UUID.fromString(jwt.getSubject()),UUID.fromString(jwt.getClaimAsString("escuela_id")));
        }catch(IllegalArgumentException|NullPointerException e){throw new ConsultaCatalogoException(SIN_ACCESO,"No tienes acceso a esta consulta.");}
    }
    @GetMapping public ResponseEntity<CatalogoRequisitosDto> consultar(@AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(consultar.ejecutar(contexto(jwt)));
    }
    @GetMapping("/{requisitoId}/formato") public ResponseEntity<InputStreamResource> descargar(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID requisitoId) {
        var archivo=descargar.ejecutar(contexto(jwt),requisitoId);
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).contentType(MediaType.APPLICATION_OCTET_STREAM).contentLength(archivo.tamanio())
            .header(HttpHeaders.CONTENT_DISPOSITION,ContentDisposition.attachment().filename(archivo.nombre(),StandardCharsets.UTF_8).build().toString())
            .header("X-Content-Type-Options","nosniff").body(new InputStreamResource(archivo.contenido()));
    }
}
