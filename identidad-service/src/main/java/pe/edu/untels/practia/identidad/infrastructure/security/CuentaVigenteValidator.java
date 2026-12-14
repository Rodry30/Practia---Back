package pe.edu.untels.practia.identidad.infrastructure.security;
import java.util.UUID;import org.springframework.stereotype.Component;
import org.springframework.security.oauth2.core.*;import org.springframework.security.oauth2.jwt.Jwt;
import pe.edu.untels.practia.identidad.application.port.GestionUsuariosPort;
@Component public class CuentaVigenteValidator implements OAuth2TokenValidator<Jwt> {
 private final GestionUsuariosPort repo;public CuentaVigenteValidator(GestionUsuariosPort r){repo=r;}
 public OAuth2TokenValidatorResult validate(Jwt jwt){try{Number version=jwt.getClaim("version_token");long v=version==null?0:version.longValue();var cuenta=repo.buscar(UUID.fromString(jwt.getSubject()),false);if(cuenta.isPresent()){var u=cuenta.get();boolean modo=false;String admin=jwt.getClaimAsString("administrador_id");if(admin!=null){Number av=jwt.getClaim("version_administrador");var a=repo.buscar(UUID.fromString(admin),false);modo=av!=null&&a.isPresent()&&a.get().activo()&&a.get().rol().equals("ADMINISTRADOR")&&!a.get().cambiarPassword()&&a.get().version()==av.longValue()&&!u.rol().equals("ADMINISTRADOR")&&!Boolean.TRUE.equals(jwt.getClaim("cambiar_password"));if(!modo)return fallo();}if(u.activo()&&u.version()==v&&jwt.getClaimAsStringList("roles").equals(java.util.List.of(u.rol()))&&u.escuelaId().toString().equals(jwt.getClaimAsString("escuela_id"))&&(modo||u.cambiarPassword()==Boolean.TRUE.equals(jwt.getClaim("cambiar_password"))))return OAuth2TokenValidatorResult.success();}}catch(Exception ignored){}return fallo();}
 private OAuth2TokenValidatorResult fallo(){return OAuth2TokenValidatorResult.failure(new OAuth2Error("invalid_token","La cuenta o la sesión ya no está vigente.",null));}
}
