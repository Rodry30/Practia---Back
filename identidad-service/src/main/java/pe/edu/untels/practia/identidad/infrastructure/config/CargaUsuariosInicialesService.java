package pe.edu.untels.practia.identidad.infrastructure.config;

import java.util.*;
import java.util.function.Supplier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import pe.edu.untels.practia.identidad.application.usecase.GestionUsuariosUseCase;

@Service
public class CargaUsuariosInicialesService {
 public static final String CLAVE="usuarios-actuales-v1";
 public record Perfil(UUID id,String email,String nombre,String rol,UUID escuela_id,Boolean activo){}
 public record Resultado(boolean aplicada,int cantidad){}
 private record Existente(UUID id,String email,String rol,UUID escuela,boolean activo){}
 private final JdbcTemplate jdbc;
 private final PasswordEncoder passwords;
 private final TransactionTemplate tx;
 public CargaUsuariosInicialesService(JdbcTemplate jdbc,PasswordEncoder passwords,PlatformTransactionManager manager){this.jdbc=jdbc;this.passwords=passwords;this.tx=new TransactionTemplate(manager);}

 public Resultado ejecutar(Supplier<List<Perfil>> lector,String password){
  return tx.execute(status->{
   jdbc.query("SELECT pg_advisory_xact_lock(hashtextextended(?,0))",r->{return null;},CLAVE);
   if(Boolean.TRUE.equals(jdbc.queryForObject("SELECT EXISTS(SELECT 1 FROM inicializacion_usuarios WHERE clave=?)",Boolean.class,CLAVE)))return new Resultado(false,0);
   GestionUsuariosUseCase.validarPassword(password);
   var perfiles=lector.get();
   validar(perfiles);
   // Compartir el bloqueo con la gestión administrativa de responsables.
   perfiles.stream().filter(p->Set.of("SECRETARIA","COMISION").contains(p.rol())).map(p->"responsable:"+p.escuela_id()+":"+p.rol()).distinct().sorted().forEach(clave->jdbc.query("SELECT pg_advisory_xact_lock(hashtextextended(?,0))",r->{return null;},clave));
   var ids=new HashSet<UUID>();var correos=new HashSet<String>();
   for(var p:perfiles){ids.add(p.id());correos.add(p.email().strip().toLowerCase(Locale.ROOT));}
   var demos=jdbc.query("SELECT id,email,rol,escuela_id,activo FROM usuario WHERE escuela_id='00000000-0000-0000-0000-000000000001' AND activo AND lower(email) IN('estudiante@practia.local','secretaria@practia.local','comision@practia.local','docente@practia.local','administrador@practia.local')",(r,n)->new Existente(r.getObject("id",UUID.class),r.getString("email"),r.getString("rol"),r.getObject("escuela_id",UUID.class),r.getBoolean("activo")));
   for(var d:demos)if(!ids.contains(d.id())&&!correos.contains(d.email().toLowerCase(Locale.ROOT)))jdbc.update("UPDATE usuario SET activo=false,version_token=version_token+1 WHERE id=?",d.id());
   var ordenados=new ArrayList<>(perfiles);ordenados.sort(Comparator.comparing(Perfil::activo).thenComparing(p->p.id().toString()));
   for(var p:ordenados){
    String email=p.email().strip().toLowerCase(Locale.ROOT);
    var existentes=jdbc.query("SELECT id,email,rol,escuela_id,activo FROM usuario WHERE id=? OR lower(email)=? FOR UPDATE",(r,n)->new Existente(r.getObject("id",UUID.class),r.getString("email"),r.getString("rol"),r.getObject("escuela_id",UUID.class),r.getBoolean("activo")),p.id(),email);
    if(existentes.size()>1)throw new IllegalStateException("Un UUID y un correo del listado inicial corresponden a cuentas distintas.");
    if(!existentes.isEmpty()&&(!existentes.getFirst().rol().equals(p.rol())||!existentes.getFirst().escuela().equals(p.escuela_id())))throw new IllegalStateException("Una cuenta inicial ya existe con otro rol o Escuela. No se cambian sus asignaciones.");
    UUID id=existentes.isEmpty()?p.id():existentes.getFirst().id();
    if(p.activo()&&Set.of("SECRETARIA","COMISION").contains(p.rol())&&Boolean.TRUE.equals(jdbc.queryForObject("SELECT EXISTS(SELECT 1 FROM usuario WHERE escuela_id=? AND rol=? AND activo AND id<>?)",Boolean.class,p.escuela_id(),p.rol(),id)))throw new IllegalStateException("Hay otro responsable habilitado fuera de la carga inicial. Revisa las cuentas de la Escuela.");
    String hash=passwords.encode(password);
    if(existentes.isEmpty())jdbc.update("INSERT INTO usuario(id,email,password_hash,nombre,rol,escuela_id,activo,version_token,cambiar_password) VALUES(?,?,?,?,?,?,?,0,true)",id,email,hash,p.nombre().strip(),p.rol(),p.escuela_id(),p.activo());
    else jdbc.update("UPDATE usuario SET email=?,nombre=?,password_hash=?,activo=?,cambiar_password=true,version_token=version_token+1 WHERE id=?",email,p.nombre().strip(),hash,p.activo(),id);
   }
   jdbc.update("INSERT INTO inicializacion_usuarios(clave,cantidad) VALUES(?,?)",CLAVE,perfiles.size());
   return new Resultado(true,perfiles.size());
  });
 }

 private void validar(List<Perfil> perfiles){
  if(perfiles==null||perfiles.isEmpty())throw new IllegalStateException("El listado inicial no contiene usuarios.");
  var ids=new HashSet<UUID>();var correos=new HashSet<String>();var responsables=new HashSet<String>();boolean admin=false;
  for(var p:perfiles){
   if(p==null||p.id()==null||p.email()==null||p.nombre()==null||p.nombre().strip().length()<2||p.nombre().length()>255||p.rol()==null||!Set.of("ESTUDIANTE","SECRETARIA","COMISION","DOCENTE","ADMINISTRADOR").contains(p.rol())||p.escuela_id()==null||p.activo()==null||p.email().length()>255||!p.email().strip().matches("[^ @]+@[^ @]+[.][^ @]+")||p.nombre().codePoints().anyMatch(Character::isISOControl))throw new IllegalStateException("Hay un perfil incompleto o inválido en el listado inicial.");
   if(!ids.add(p.id())||!correos.add(p.email().strip().toLowerCase(Locale.ROOT)))throw new IllegalStateException("Hay UUID o correos duplicados en el listado inicial.");
   if(!Boolean.TRUE.equals(jdbc.queryForObject("SELECT EXISTS(SELECT 1 FROM escuela_acceso WHERE id=?)",Boolean.class,p.escuela_id())))throw new IllegalStateException("Falta una Escuela del listado inicial.");
   if(p.activo()&&Set.of("SECRETARIA","COMISION").contains(p.rol())&&!responsables.add(p.escuela_id()+":"+p.rol()))throw new IllegalStateException("Hay más de un responsable habilitado del mismo rol y Escuela.");
   if(p.activo()&&p.rol().equals("ADMINISTRADOR"))admin=true;
  }
  if(!admin)throw new IllegalStateException("La carga inicial necesita al menos un Administrador habilitado.");
 }
}
