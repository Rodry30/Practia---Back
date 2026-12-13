package pe.edu.untels.practia.evaluacion.application.port;
import java.util.UUID;
public interface InformeOrigenPort {
 record Fuente(UUID documentoId,String nombre,long tamanio,String sha256,UUID escuelaId,
   UUID derivacionId,int version,String estado) {}
 Fuente consultar(UUID expediente,String token);
 byte[] descargar(UUID expediente,UUID documento,String token);
}
