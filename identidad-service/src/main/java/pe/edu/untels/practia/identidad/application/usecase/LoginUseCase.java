package pe.edu.untels.practia.identidad.application.usecase;
import java.time.*;
import java.util.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import pe.edu.untels.practia.identidad.domain.repository.CuentaAccesoRepository;
@Service
public class LoginUseCase {
    private final CuentaAccesoRepository users; private final PasswordEncoder passwords; private final JwtEncoder encoder;
    private final String issuer; private final long minutes;
    public LoginUseCase(CuentaAccesoRepository users, PasswordEncoder passwords, JwtEncoder encoder,
        @Value("${practia.security.issuer}") String issuer, @Value("${practia.identity.token-minutes}") long minutes) {
        this.users=users; this.passwords=passwords; this.encoder=encoder; this.issuer=issuer; this.minutes=minutes;
    }
    public Map<String, Object> execute(String email, String password) {
        var user=users.findByEmailIgnoreCase(email.trim()).filter(u -> u.activo() && passwords.matches(password,u.passwordHash()))
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Credenciales incorrectas"));
        var now=Instant.now(); var expires=now.plusSeconds(minutes*60);
        var claims=JwtClaimsSet.builder().issuer(issuer).subject(user.id().toString()).issuedAt(now).expiresAt(expires)
            .claim("version_token",user.versionToken()).claim("cambiar_password",user.cambiarPassword()).claim("roles",List.of(user.rol())).claim("nombre",user.nombre()).claim("escuela_id",user.escuelaId().toString()).build();
        var header=JwsHeader.with(SignatureAlgorithm.RS256).keyId("practia-local-v1").build();
        String token=encoder.encode(JwtEncoderParameters.from(header,claims)).getTokenValue();
        return Map.of("accessToken",token,"tokenType","Bearer","expiresIn",minutes*60,"nombre",user.nombre(),"rol",user.rol(),"cambiarPassword",user.cambiarPassword());
    }
}
