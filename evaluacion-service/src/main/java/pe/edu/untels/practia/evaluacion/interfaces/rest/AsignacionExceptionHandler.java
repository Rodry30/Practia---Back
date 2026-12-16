package pe.edu.untels.practia.evaluacion.interfaces.rest;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.dao.*;
import pe.edu.untels.practia.evaluacion.application.usecase.AsignacionException;
@RestControllerAdvice(assignableTypes={AccesoReferenciaDocenteController.class,AsignacionCalificadorController.class,EnvioInformeController.class,InformesDocenteController.class,RevisionInformeController.class,FormalizacionObservacionesController.class,ComunicacionObservacionesController.class,SubsanacionInformeController.class,RemisionSubsanacionController.class,ConformidadInformeController.class,ValidacionInformeController.class,SeguimientoInformeController.class,ChatInformeController.class,RevisionAsistidaController.class})
public class AsignacionExceptionHandler {
 public record ErrorDto(String codigo,String mensaje) {}
 private ResponseEntity<ErrorDto> error(int status,String codigo,String mensaje){return ResponseEntity.status(status).cacheControl(CacheControl.noStore()).body(new ErrorDto(codigo,mensaje));}
 @ExceptionHandler(AsignacionException.class) ResponseEntity<ErrorDto> negocio(AsignacionException e){return error(e.status(),e.codigo(),e.getMessage());}
 @ExceptionHandler({MethodArgumentTypeMismatchException.class,HttpMessageNotReadableException.class,org.springframework.web.multipart.support.MissingServletRequestPartException.class}) ResponseEntity<ErrorDto> invalido(){return error(400,"DATOS_INVALIDOS","Revisa los datos de la operación.");}
 @ExceptionHandler(DuplicateKeyException.class) ResponseEntity<ErrorDto> conflicto(){return error(409,"ASIGNACION_EN_CONFLICTO","El identificador ya fue utilizado o la operación ya fue registrada. Actualiza el expediente.");}
 @ExceptionHandler(org.springframework.web.multipart.MaxUploadSizeExceededException.class) ResponseEntity<ErrorDto> excesivo(){return error(413,"PDF_EXCESIVO","El PDF puede ocupar hasta 10 MB.");}
 @ExceptionHandler(DataAccessException.class) ResponseEntity<ErrorDto> datos(){return error(503,"ASIGNACION_NO_DISPONIBLE","No pudimos registrar la operación. Reintenta con los mismos datos.");}
}
