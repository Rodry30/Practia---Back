package pe.edu.untels.practia.identidad.infrastructure.config;

import java.nio.file.*;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
@Order(-100)
@ConditionalOnProperty(name="practia.initial-users.enabled",havingValue="true")
public class UsuariosInicialesRunner implements CommandLineRunner {
 public record Lista(List<CargaUsuariosInicialesService.Perfil> usuarios){}
 private final CargaUsuariosInicialesService caso;private final String archivo,password;
 public UsuariosInicialesRunner(CargaUsuariosInicialesService caso,@Value("${practia.initial-users.file}") String archivo,@Value("${practia.demo.password}") String password){this.caso=caso;this.archivo=archivo;this.password=password;}
 @Override public void run(String... args){
  var r=caso.ejecutar(()->{try{return new JsonMapper().readValue(Files.readString(Path.of(archivo)),Lista.class).usuarios();}catch(Exception e){throw new IllegalStateException("No se pudo leer el listado inicial. Copia usuarios-actuales.local.json al directorio de seeds o desactiva INITIAL_USERS_ENABLED para esta instalación.",e);}},password);
  System.getLogger(getClass().getName()).log(System.Logger.Level.INFO,r.aplicada()?"Carga inicial de usuarios aplicada: "+r.cantidad()+" cuentas. Cambio de contraseña obligatorio.":"Carga inicial de usuarios ya aplicada. Se conservan las cuentas y contraseñas actuales.");
 }
}
