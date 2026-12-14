package pe.edu.untels.practia.asistenciaia.interfaces.rest;
import org.springframework.http.*;import org.springframework.web.bind.annotation.*;import org.springframework.web.server.ResponseStatusException;
@RestControllerAdvice(assignableTypes=AnalisisIaController.class) public class AnalisisIaExceptionHandler {
 public record Error(String codigo,String mensaje){}
 @ExceptionHandler(ResponseStatusException.class) public ResponseEntity<Error> negocio(ResponseStatusException e){return ResponseEntity.status(e.getStatusCode()).cacheControl(CacheControl.noStore()).body(new Error("ANALISIS_IA",e.getReason()));}
 @ExceptionHandler(org.springframework.dao.DuplicateKeyException.class) public ResponseEntity<Error> repetido(){return ResponseEntity.status(409).body(new Error("CLAVE_IA_REUTILIZADA","El identificador de análisis ya fue utilizado."));}
 @ExceptionHandler(org.springframework.dao.DataAccessException.class) public ResponseEntity<Error> datos(){return ResponseEntity.status(503).body(new Error("IA_NO_DISPONIBLE","No pudimos acceder al análisis. Reintenta la consulta."));}
}
