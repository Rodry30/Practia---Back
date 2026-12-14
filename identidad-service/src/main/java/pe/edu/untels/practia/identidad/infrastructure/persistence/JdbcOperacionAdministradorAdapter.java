package pe.edu.untels.practia.identidad.infrastructure.persistence;
import java.util.*;import org.springframework.jdbc.core.JdbcTemplate;import org.springframework.stereotype.Repository;
import pe.edu.untels.practia.identidad.application.port.*;
@Repository public class JdbcOperacionAdministradorAdapter implements OperacionAdministradorPort {
 private final JdbcTemplate jdbc;public JdbcOperacionAdministradorAdapter(JdbcTemplate j){jdbc=j;}
 public List<GestionUsuariosPort.Cuenta> listar(String q,String rol,int limite,int offset){return jdbc.query("SELECT id,email,nombre,rol,escuela_id,activo,version_token,cambiar_password FROM usuario WHERE activo AND rol IN('ESTUDIANTE','SECRETARIA','COMISION','DOCENTE') AND (?='' OR rol=?) AND (position(lower(?) in lower(nombre))>0 OR position(lower(?) in lower(email))>0) ORDER BY nombre,id LIMIT ? OFFSET ?",(r,n)->new GestionUsuariosPort.Cuenta(r.getObject("id",UUID.class),r.getString("email"),r.getString("nombre"),r.getString("rol"),r.getObject("escuela_id",UUID.class),true,r.getLong("version_token"),r.getBoolean("cambiar_password"),""),rol,rol,q,q,limite,offset);}
 public void auditar(UUID admin,UUID usuario,String accion,String metodo,String ruta){jdbc.update("INSERT INTO auditoria_operacion_admin(id,administrador_id,usuario_id,accion,metodo,ruta) VALUES(?,?,?,?,?,?)",UUID.randomUUID(),admin,usuario,accion,metodo,ruta);}
}
