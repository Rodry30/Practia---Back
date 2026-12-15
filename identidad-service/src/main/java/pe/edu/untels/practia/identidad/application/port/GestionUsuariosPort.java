package pe.edu.untels.practia.identidad.application.port;
import java.util.*;
public interface GestionUsuariosPort {
 record Cuenta(UUID id,String email,String nombre,String rol,UUID escuelaId,boolean activo,long version,boolean cambiarPassword,String hash){}
 record Escuela(UUID id,String nombre){}
 List<Cuenta> listar(String busqueda,String rol,int limite,int offset);
 List<Cuenta> listarFiltrado(String busqueda,String rol,UUID escuelaId,Boolean activo,int limite,int offset);
 void bloquearResponsable(UUID escuela,String rol);
 void reemplazarResponsable(UUID escuela,String rol,UUID excepto,UUID actor);
 List<Escuela> escuelas();
 boolean escuela(UUID id);
 Optional<Cuenta> buscar(UUID id,boolean bloqueo);
 void bloquearAlta(UUID id);
 void guardar(Cuenta c,UUID actor,boolean nueva,String accion);
}
