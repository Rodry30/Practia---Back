package pe.edu.untels.practia.expedientes.application.port;
import java.util.UUID;
public interface ArchivoConstanciaPort {
 String guardar(UUID expediente,UUID constancia,byte[] pdf);
 byte[] leer(String referencia);
 void eliminar(String referencia);
}
