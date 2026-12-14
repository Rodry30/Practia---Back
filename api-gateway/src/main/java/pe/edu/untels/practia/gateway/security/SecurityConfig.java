package pe.edu.untels.practia.gateway.security;
import java.util.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.web.cors.*;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;
@Configuration
public class SecurityConfig {
    @Bean SecurityWebFilterChain security(ServerHttpSecurity http, UrlBasedCorsConfigurationSource cors) {
        return http.csrf(ServerHttpSecurity.CsrfSpec::disable)
          .cors(c -> c.configurationSource(cors))
          .authorizeExchange(a -> a.pathMatchers("/actuator/health","/actuator/health/**","/api/auth/login","/api/auth/jwks.json","/api/auth/registro/escuelas","/api/auth/registro/estudiantes").permitAll().anyExchange().authenticated())
          .oauth2ResourceServer(o -> o.jwt(j -> {})).build();
    }
    @Bean ReactiveJwtDecoder jwtDecoder(@Value("${JWK_SET_URI:http://localhost:8081/api/auth/jwks.json}") String uri, @Value("${JWT_ISSUER:practia}") String issuer) {
        var decoder=NimbusReactiveJwtDecoder.withJwkSetUri(uri).build();
        decoder.setJwtValidator(JwtValidators.createDefaultWithIssuer(issuer)); return decoder;
    }
    @Bean UrlBasedCorsConfigurationSource cors(@Value("${CORS_ALLOWED_ORIGINS:http://localhost:4200}") String origins) {
        var config=new CorsConfiguration(); config.setAllowedOrigins(Arrays.stream(origins.split(",")).map(String::trim).toList());
        config.setAllowedMethods(List.of("GET","POST","PUT","PATCH","DELETE","OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization","Content-Type","X-Request-Id")); config.setMaxAge(3600L);
        var source=new UrlBasedCorsConfigurationSource(); source.registerCorsConfiguration("/**",config); return source;
    }
}
