package pe.edu.untels.practia.identidad.interfaces.rest;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.dao.DataAccessException;
@RestControllerAdvice(assignableTypes=DocentesController.class)
public class DocentesExceptionHandler {
 public record ErrorDto(String codigo,String mensaje) {}
 @ExceptionHandler(ResponseStatusException.class) ResponseEntity<ErrorDto> estado(ResponseStatusException e){return ResponseEntity.status(e.getStatusCode()).cacheControl(CacheControl.noStore()).body(new ErrorDto("DOCENTES_NO_DISPONIBLES",e.getReason()));}
 @ExceptionHandler(MethodArgumentTypeMismatchException.class) ResponseEntity<ErrorDto> datos(){return ResponseEntity.badRequest().body(new ErrorDto("DATOS_INVALIDOS","Revisa el identificador y los filtros."));}
 @ExceptionHandler(DataAccessException.class) ResponseEntity<ErrorDto> fallo(){return ResponseEntity.status(503).body(new ErrorDto("DIRECTORIO_NO_DISPONIBLE","No pudimos consultar los docentes. Reintenta en unos momentos."));}
}
