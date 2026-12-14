package pe.edu.untels.practia.identidad.infrastructure.security;
import java.util.UUID;import org.springframework.stereotype.Component;
import org.springframework.security.oauth2.core.*;import org.springframework.security.oauth2.jwt.Jwt;
import pe.edu.untels.practia.identidad.application.port.GestionUsuariosPort;
@Component public class CuentaVigenteValidator implements OAuth2TokenValidator<Jwt> {
 private final GestionUsuariosPort repo;public CuentaVigenteValidator(GestionUsuariosPort r){repo=r;}
 public OAuth2TokenValidatorResult validate(Jwt jwt){try{Number version=jwt.getClaim("version_token");long v=version==null?0:version.longValue();var c=repo.buscar(UUID.fromString(jwt.getSubject()),false);if(c.isPresent()){var u=c.get();if(u.activo()&&u.version()==v&&jwt.getClaimAsStringList("roles").equals(java.util.List.of(u.rol()))&&u.escuelaId().toString().equals(jwt.getClaimAsString("escuela_id"))&&u.cambiarPassword()==Boolean.TRUE.equals(jwt.getClaim("cambiar_password")))return OAuth2TokenValidatorResult.success();}}catch(Exception ignored){}return OAuth2TokenValidatorResult.failure(new OAuth2Error("invalid_token","La cuenta o la sesión ya no está vigente.",null));}
}
