package pe.edu.untels.practia.identidad.application.usecase;
import java.util.*;import org.springframework.stereotype.Service;import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.PlatformTransactionManager;import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.server.ResponseStatusException;import org.springframework.http.HttpStatus;
import pe.edu.untels.practia.identidad.application.port.GestionUsuariosPort;
@Service public class RegistrarEstudianteUseCase {
 private final GestionUsuariosPort repo;private final PasswordEncoder passwords;private final TransactionTemplate tx;
 public RegistrarEstudianteUseCase(GestionUsuariosPort r,PasswordEncoder p,PlatformTransactionManager m){repo=r;passwords=p;tx=new TransactionTemplate(m);}
 public record Comando(UUID id,String nombre,String email,UUID escuelaId,String password){}
 public record Recibo(UUID id,String email,boolean nuevo){}
 public static String correoInstitucional(String email){String e=email==null?"":email.strip().toLowerCase(Locale.ROOT);String local=e.contains("@")?e.substring(0,e.indexOf('@')):"";if(e.length()>255||!e.matches("[a-z0-9.!#$%&'*+/=?^_`{|}~-]+@untels[.]edu[.]pe")||local.startsWith(".")||local.endsWith(".")||local.contains(".."))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Usa un correo institucional con el dominio exacto @untels.edu.pe.");return e;}
 public Recibo ejecutar(Comando cmd,UUID administrador){if(cmd==null||cmd.id()==null||cmd.escuelaId()==null||cmd.nombre()==null||cmd.nombre().strip().length()<2||cmd.nombre().strip().length()>255||cmd.nombre().codePoints().anyMatch(Character::isISOControl))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Completa nombre, correo y Escuela.");String email=correoInstitucional(cmd.email());GestionUsuariosUseCase.validarPassword(cmd.password());String nombre=cmd.nombre().strip();
  return tx.execute(s->{repo.bloquearAlta(cmd.id());var old=repo.buscar(cmd.id(),false);if(old.isPresent()){var c=old.get();if(!c.rol().equals("ESTUDIANTE")||!c.email().equals(email)||!c.nombre().equals(nombre)||!c.escuelaId().equals(cmd.escuelaId())||!c.activo()||c.version()!=0||!passwords.matches(cmd.password(),c.hash()))throw new ResponseStatusException(HttpStatus.CONFLICT,"La cuenta ya fue registrada con otros datos.");return new Recibo(c.id(),c.email(),false);}if(!repo.escuela(cmd.escuelaId()))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Selecciona una Escuela registrada.");var c=new GestionUsuariosPort.Cuenta(cmd.id(),email,nombre,"ESTUDIANTE",cmd.escuelaId(),true,0,false,passwords.encode(cmd.password()));repo.guardar(c,administrador==null?c.id():administrador,true,"REGISTRAR_ESTUDIANTE");return new Recibo(c.id(),c.email(),true);});
 }
}
