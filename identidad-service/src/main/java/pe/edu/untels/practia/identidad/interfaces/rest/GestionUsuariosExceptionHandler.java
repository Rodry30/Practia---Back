package pe.edu.untels.practia.identidad.interfaces.rest;
import org.springframework.http.*;import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;import org.springframework.dao.*;
@RestControllerAdvice(assignableTypes={NombresEstudiantesController.class,GestionEscuelasController.class,GestionUsuariosController.class,PasswordController.class,RegistroEstudianteController.class,OperacionAdministradorController.class})
public class GestionUsuariosExceptionHandler {
 public record Error(String codigo,String mensaje){}
 private ResponseEntity<Error> error(int s,String c,String m){return ResponseEntity.status(s).cacheControl(CacheControl.noStore()).body(new Error(c,m));}
 @ExceptionHandler(ResponseStatusException.class) ResponseEntity<Error> negocio(ResponseStatusException e){return error(e.getStatusCode().value(),"GESTION_CUENTA",e.getReason());}
 @ExceptionHandler(DuplicateKeyException.class) ResponseEntity<Error> duplicado(){return error(409,"CUENTA_DUPLICADA","El correo, nombre de Escuela o identificador ya está registrado.");}
 @ExceptionHandler(DataAccessException.class) ResponseEntity<Error> datos(){return error(503,"CUENTA_NO_DISPONIBLE","No pudimos guardar la cuenta. Conserva los datos para reintentar.");}
 @ExceptionHandler({org.springframework.http.converter.HttpMessageNotReadableException.class,org.springframework.web.method.annotation.MethodArgumentTypeMismatchException.class}) ResponseEntity<Error> invalido(){return error(400,"DATOS_INVALIDOS","Revisa los datos enviados.");}
}
