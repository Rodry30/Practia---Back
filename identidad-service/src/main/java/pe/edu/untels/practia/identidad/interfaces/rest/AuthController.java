package pe.edu.untels.practia.identidad.interfaces.rest;
import java.util.Map;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import com.nimbusds.jose.jwk.JWKSet;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import pe.edu.untels.practia.identidad.application.usecase.LoginUseCase;
import pe.edu.untels.practia.identidad.infrastructure.security.IdentityKeys;
@RestController @RequestMapping("/api/auth")
public class AuthController {
    private final LoginUseCase login; private final IdentityKeys keys;
    public AuthController(LoginUseCase login, IdentityKeys keys) { this.login=login; this.keys=keys; }
    public record LoginRequest(@NotBlank @Email String email, @NotBlank String password) {}
    @PostMapping("/login") public Map<String,Object> login(@Valid @RequestBody LoginRequest request) { return login.execute(request.email(),request.password()); }
    @GetMapping("/jwks.json") public Map<String,Object> jwks() { return new JWKSet(keys.key().toPublicJWK()).toJSONObject(); }
    @GetMapping("/me") public Map<String,Object> me(@AuthenticationPrincipal Jwt jwt) { return Map.of("id",jwt.getSubject(),"nombre",jwt.getClaimAsString("nombre"),"roles",jwt.getClaimAsStringList("roles"),"escuelaId",jwt.getClaimAsString("escuela_id")); }
}
