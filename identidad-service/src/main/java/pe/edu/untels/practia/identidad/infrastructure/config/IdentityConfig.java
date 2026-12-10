package pe.edu.untels.practia.identidad.infrastructure.config;
import com.nimbusds.jose.jwk.*;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import org.springframework.context.annotation.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.*;
import pe.edu.untels.practia.identidad.infrastructure.security.IdentityKeys;
@Configuration
public class IdentityConfig {
    @Bean PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }
    @Bean JwtEncoder jwtEncoder(IdentityKeys keys) { return new NimbusJwtEncoder(new ImmutableJWKSet<>(new JWKSet(keys.key()))); }
}
