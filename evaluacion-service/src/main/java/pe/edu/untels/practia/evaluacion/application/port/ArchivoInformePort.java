package pe.edu.untels.practia.evaluacion.application.port;
import java.util.UUID;
public interface ArchivoInformePort {
 String guardar(UUID informe,UUID version,byte[] contenido);
 byte[] leer(String referencia);
 void eliminar(String referencia);
}
