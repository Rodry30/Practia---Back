package pe.edu.untels.practia.expedientes.application.port;
import java.io.InputStream;
public interface ArchivoFormatoPort {
    boolean disponible(String referencia);
    ArchivoFormato abrir(String referencia,String nombre);
    record ArchivoFormato(String nombre,long tamanio,InputStream contenido) {}
}
