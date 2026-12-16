package pe.edu.untels.practia.expedientes.interfaces.rest;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.dao.DataAccessException;
import java.io.IOException;
import pe.edu.untels.practia.expedientes.application.usecase.SolicitudException;
@RestControllerAdvice(assignableTypes={ReferenciasTramiteController.class,SolicitudesController.class,SecretariaExpedientesController.class,ComisionExpedientesController.class,ConstanciasSecretariaController.class,ConstanciasEstudianteController.class,SeguimientoSolicitudController.class})
public class SolicitudExceptionHandler {
 public record ErrorDto(String codigo,String mensaje) {}
 private ResponseEntity<ErrorDto> error(int status,String code,String message){return ResponseEntity.status(status).cacheControl(CacheControl.noStore()).body(new ErrorDto(code,message));}
 @ExceptionHandler(SolicitudException.class) ResponseEntity<ErrorDto> negocio(SolicitudException e){return error(e.status(),e.codigo(),e.getMessage());}
 @ExceptionHandler({MissingServletRequestPartException.class,HttpMessageNotReadableException.class,MethodArgumentTypeMismatchException.class}) ResponseEntity<ErrorDto> invalido(Exception e){return error(400,"PETICION_INVALIDA","Revisa los datos de la petición.");}
 @ExceptionHandler(MaxUploadSizeExceededException.class) ResponseEntity<ErrorDto> grande(){return error(413,"ARCHIVO_GRANDE","Máximo 10 MB por archivo y 50 MB de documentos por envío.");}
 @ExceptionHandler(HttpMediaTypeNotSupportedException.class) ResponseEntity<ErrorDto> tipo(){return error(415,"PETICION_NO_ADMITIDA","Envía datos JSON y archivos PDF mediante multipart/form-data.");}
 @ExceptionHandler(org.springframework.dao.DuplicateKeyException.class) ResponseEntity<ErrorDto> duplicado(){return error(409,"IDENTIFICADOR_REUTILIZADO","El identificador de la operación ya fue utilizado. Actualiza el expediente.");}
 @ExceptionHandler({DataAccessException.class,IOException.class}) ResponseEntity<ErrorDto> indisponible(Exception e){return error(503,"ENVIO_NO_DISPONIBLE","No pudimos completar la operación. Reintenta la misma operación.");}
}
