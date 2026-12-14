package pe.edu.untels.practia.expedientes.infrastructure.security;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.server.resource.authentication.*;
import org.springframework.security.web.SecurityFilterChain;
@Configuration
public class SecurityConfig {
    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        var roles = new JwtGrantedAuthoritiesConverter();
        roles.setAuthoritiesClaimName("roles"); roles.setAuthorityPrefix("ROLE_");
        var converter = new JwtAuthenticationConverter(); converter.setJwtGrantedAuthoritiesConverter(roles);
        return http.csrf(csrf -> csrf.disable())
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(a -> a.requestMatchers("/actuator/health", "/actuator/health/**").permitAll().requestMatchers("/api/expedientes/comision/expedientes", "/api/expedientes/comision/expedientes/**").hasRole("COMISION").requestMatchers("/api/expedientes/secretaria/expedientes", "/api/expedientes/secretaria/expedientes/**").hasRole("SECRETARIA").requestMatchers("/api/expedientes/constancias", "/api/expedientes/constancias/**").hasRole("ESTUDIANTE").requestMatchers("/api/expedientes/requisitos", "/api/expedientes/requisitos/**", "/api/expedientes/solicitudes", "/api/expedientes/solicitudes/**").hasRole("ESTUDIANTE").requestMatchers("/api/expedientes/secretaria/constancias", "/api/expedientes/secretaria/constancias/**").hasRole("SECRETARIA").anyRequest().authenticated())
            .oauth2ResourceServer(o -> o.jwt(j -> j.jwtAuthenticationConverter(converter))).build();
    }
    @Bean
    JwtDecoder jwtDecoder(@Value("${practia.security.jwk-set-uri}") String jwks, @Value("${practia.security.issuer}") String issuer) {
        var decoder = NimbusJwtDecoder.withJwkSetUri(jwks).build();
        decoder.setJwtValidator(JwtValidators.createDefaultWithIssuer(issuer));
        return decoder;
    }
}
