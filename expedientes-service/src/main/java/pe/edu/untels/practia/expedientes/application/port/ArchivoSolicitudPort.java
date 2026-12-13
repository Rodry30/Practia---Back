package pe.edu.untels.practia.expedientes.application.port;
import java.util.UUID;
import java.io.InputStream;
public interface ArchivoSolicitudPort {
 String guardar(UUID expedienteId,UUID documentoId,byte[] contenido);
 InputStream abrir(String referencia);
 void eliminarEnvioRevertido(UUID expedienteId);
}
