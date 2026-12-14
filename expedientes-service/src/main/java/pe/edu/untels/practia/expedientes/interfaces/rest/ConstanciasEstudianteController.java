package pe.edu.untels.practia.expedientes.interfaces.rest;

import java.nio.charset.StandardCharsets;
import java.util.UUID;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import pe.edu.untels.practia.expedientes.application.usecase.ConsultarConstanciaEstudianteUseCase;

@RestController
@RequestMapping("/api/expedientes/constancias")
public class ConstanciasEstudianteController {
    private final ConsultarConstanciaEstudianteUseCase caso;
    public ConstanciasEstudianteController(ConsultarConstanciaEstudianteUseCase caso) {this.caso=caso;}

    @GetMapping
    public ResponseEntity<ConsultarConstanciaEstudianteUseCase.Pagina> listar(@AuthenticationPrincipal Jwt jwt,
            @RequestParam(defaultValue="0") int pagina,@RequestParam(defaultValue="20") int tamanio) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .body(caso.listar(SolicitudesController.contexto(jwt),pagina,tamanio));
    }
    @GetMapping("/{expedienteId}")
    public ResponseEntity<ConsultarConstanciaEstudianteUseCase.ConstanciaDto> consultar(
            @AuthenticationPrincipal Jwt jwt,@PathVariable UUID expedienteId) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .body(caso.consultar(SolicitudesController.contexto(jwt),expedienteId));
    }
    @GetMapping("/{expedienteId}/archivo")
    public ResponseEntity<byte[]> descargar(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID expedienteId) {
        var archivo=caso.descargar(SolicitudesController.contexto(jwt),expedienteId);
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).contentType(MediaType.APPLICATION_PDF)
                .contentLength(archivo.contenido().length).header("X-Content-Type-Options","nosniff")
                .header(HttpHeaders.CONTENT_DISPOSITION,ContentDisposition.attachment()
                        .filename(archivo.nombre(),StandardCharsets.UTF_8).build().toString()).body(archivo.contenido());
    }
}
