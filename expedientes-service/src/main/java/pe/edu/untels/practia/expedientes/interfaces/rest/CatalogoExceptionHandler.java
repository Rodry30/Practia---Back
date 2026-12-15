package pe.edu.untels.practia.expedientes.interfaces.rest;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import pe.edu.untels.practia.expedientes.application.usecase.ConsultaCatalogoException;
@RestControllerAdvice(assignableTypes=RequisitosController.class)
public class CatalogoExceptionHandler {
    public record ErrorDto(String codigo,String mensaje) {}
    @ExceptionHandler(ConsultaCatalogoException.class) ResponseEntity<ErrorDto> catalogo(ConsultaCatalogoException e) {
        int status=switch(e.tipo()){case SIN_ACCESO->403;case CATALOGO_NO_DISPONIBLE,FORMATO_NO_DISPONIBLE->404;case LECTURA_NO_DISPONIBLE->503;};
        return ResponseEntity.status(status).cacheControl(CacheControl.noStore()).body(new ErrorDto(e.tipo().name(),e.getMessage()));
    }
    @ExceptionHandler(pe.edu.untels.practia.expedientes.application.usecase.SolicitudException.class) ResponseEntity<ErrorDto> provision(pe.edu.untels.practia.expedientes.application.usecase.SolicitudException e){return ResponseEntity.status(e.status()).cacheControl(CacheControl.noStore()).body(new ErrorDto(e.codigo(),e.getMessage()));}
    @ExceptionHandler(MethodArgumentTypeMismatchException.class) ResponseEntity<ErrorDto> identificador() {
        return ResponseEntity.badRequest().body(new ErrorDto("IDENTIFICADOR_INVALIDO","El identificador del requisito no es válido."));
    }
}
