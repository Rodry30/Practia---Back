package pe.edu.untels.practia.identidad.infrastructure.persistence;
import java.util.*;import org.springframework.jdbc.core.*;import org.springframework.stereotype.Repository;
import pe.edu.untels.practia.identidad.application.port.GestionUsuariosPort;
@Repository public class JdbcGestionUsuariosAdapter implements GestionUsuariosPort {
 private final JdbcTemplate jdbc;public JdbcGestionUsuariosAdapter(JdbcTemplate j){jdbc=j;}
 private final RowMapper<Cuenta> mapper=(r,n)->new Cuenta(r.getObject("id",UUID.class),r.getString("email"),r.getString("nombre"),r.getString("rol"),r.getObject("escuela_id",UUID.class),r.getBoolean("activo"),r.getLong("version_token"),r.getBoolean("cambiar_password"),r.getString("password_hash"));
 public List<Cuenta> listar(String q,String rol,int limite,int offset){return jdbc.query("SELECT * FROM usuario WHERE rol IN('SECRETARIA','COMISION','DOCENTE') AND (?='' OR rol=?) AND (position(lower(?) in lower(nombre))>0 OR position(lower(?) in lower(email))>0) ORDER BY nombre,id LIMIT ? OFFSET ?",mapper,rol,rol,q,q,limite,offset);}
 public List<Escuela> escuelas(){return jdbc.query("SELECT id,nombre FROM escuela_acceso ORDER BY nombre,id",(r,n)->new Escuela(r.getObject("id",UUID.class),r.getString("nombre")));}
 public boolean escuela(UUID id){return Boolean.TRUE.equals(jdbc.queryForObject("SELECT EXISTS(SELECT 1 FROM escuela_acceso WHERE id=?)",Boolean.class,id));}
 public Optional<Cuenta> buscar(UUID id,boolean bloqueo){return jdbc.query("SELECT * FROM usuario WHERE id=?"+(bloqueo?" FOR UPDATE":""),mapper,id).stream().findFirst();}
 public void bloquearAlta(UUID id){jdbc.query("SELECT pg_advisory_xact_lock(hashtextextended(?,0))",r->{return null;},"alta:"+id);}
 public void guardar(Cuenta c,UUID actor,boolean nueva,String accion){
  if(nueva)jdbc.update("INSERT INTO usuario(id,email,nombre,rol,escuela_id,activo,password_hash,version_token,cambiar_password) VALUES(?,?,?,?,?,?,?,?,?)",c.id(),c.email(),c.nombre(),c.rol(),c.escuelaId(),c.activo(),c.hash(),c.version(),c.cambiarPassword());
  else jdbc.update("UPDATE usuario SET email=?,nombre=?,activo=?,password_hash=?,version_token=?,cambiar_password=? WHERE id=?",c.email(),c.nombre(),c.activo(),c.hash(),c.version(),c.cambiarPassword(),c.id());
  jdbc.update("INSERT INTO auditoria_cuenta(id,actor_id,usuario_id,accion,datos) VALUES(?,?,?,?,jsonb_build_object('email',?::text,'nombre',?::text,'rol',?::text,'escuelaId',?::text,'activo',?::boolean,'version',?::bigint,'cambiarPassword',?::boolean))",UUID.randomUUID(),actor,c.id(),accion,c.email(),c.nombre(),c.rol(),c.escuelaId().toString(),c.activo(),c.version(),c.cambiarPassword());
 }
}
