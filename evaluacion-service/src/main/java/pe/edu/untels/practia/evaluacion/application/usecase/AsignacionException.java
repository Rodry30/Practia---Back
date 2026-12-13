package pe.edu.untels.practia.evaluacion.application.usecase;
public class AsignacionException extends RuntimeException {
 private final int status;private final String codigo;
 public AsignacionException(int status,String codigo,String mensaje){super(mensaje);this.status=status;this.codigo=codigo;}
 public int status(){return status;}public String codigo(){return codigo;}
}
