package pe.edu.untels.practia.expedientes.application.usecase;
public class SolicitudException extends RuntimeException {
 private final int status;private final String codigo;
 public SolicitudException(int status,String codigo,String mensaje){super(mensaje);this.status=status;this.codigo=codigo;}
 public int status(){return status;}public String codigo(){return codigo;}
}
