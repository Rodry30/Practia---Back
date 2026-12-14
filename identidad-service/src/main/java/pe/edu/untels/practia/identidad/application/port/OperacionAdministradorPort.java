package pe.edu.untels.practia.identidad.application.port;
import java.util.*;
public interface OperacionAdministradorPort {
 List<GestionUsuariosPort.Cuenta> listar(String busqueda,String rol,int limite,int offset);
 void auditar(UUID administrador,UUID usuario,String accion,String metodo,String ruta);
}
