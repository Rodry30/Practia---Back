package pe.edu.untels.practia.identidad.domain.model;
import java.util.UUID;
public record CuentaAcceso(UUID id,String passwordHash,String nombre,String rol,UUID escuelaId,boolean activo,long versionToken,boolean cambiarPassword) {
 public CuentaAcceso(UUID id,String passwordHash,String nombre,String rol,UUID escuelaId,boolean activo){this(id,passwordHash,nombre,rol,escuelaId,activo,0,false);}
}
