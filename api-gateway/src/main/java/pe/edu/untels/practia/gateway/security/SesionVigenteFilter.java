package pe.edu.untels.practia.gateway.security;
import java.time.Duration;import java.util.Set;
import org.springframework.beans.factory.annotation.Value;import org.springframework.stereotype.Component;
import org.springframework.cloud.gateway.filter.*;import org.springframework.core.Ordered;
import org.springframework.http.*;import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.reactive.function.client.WebClient;import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
@Component public class SesionVigenteFilter implements GlobalFilter,Ordered {
 private final WebClient client;public SesionVigenteFilter(@Value("${IDENTIDAD_URL:http://localhost:8081}") String url){client=WebClient.builder().baseUrl(url).build();}
 public record Sesion(boolean cambiarPassword){}
 public int getOrder(){return -100;}
 public Mono<Void> filter(ServerWebExchange exchange,GatewayFilterChain chain){String path=exchange.getRequest().getPath().value();if(Set.of("/api/auth/login","/api/auth/jwks.json","/api/auth/registro/escuelas","/api/auth/registro/estudiantes").contains(path)||!path.startsWith("/api/"))return chain.filter(exchange);
  return exchange.getPrincipal().cast(JwtAuthenticationToken.class).flatMap(auth->client.get().uri("/api/auth/sesion").headers(h->{h.setBearerAuth(auth.getToken().getTokenValue());h.set("X-Practia-Operacion",exchange.getRequest().getMethod().name()+" "+path);}).exchangeToMono(r->{if(r.statusCode().is2xxSuccessful())return r.bodyToMono(Sesion.class).map(s->s.cambiarPassword()&&!Set.of("/api/auth/me","/api/auth/password","/api/auth/sesion").contains(path)?403:200);int status=r.statusCode().value()==401?401:503;return r.releaseBody().thenReturn(status);}).timeout(Duration.ofSeconds(3)).onErrorReturn(503).flatMap(status->{if(status==200)return chain.filter(exchange);exchange.getResponse().setStatusCode(HttpStatus.valueOf(status));exchange.getResponse().getHeaders().setCacheControl("no-store");exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);String json=status==403?"{\"codigo\":\"CAMBIO_PASSWORD_REQUERIDO\",\"mensaje\":\"Debes cambiar tu contraseña antes de continuar.\"}":status==401?"{\"codigo\":\"SESION_REVOCADA\",\"mensaje\":\"Vuelve a iniciar sesión.\"}":"{\"codigo\":\"IDENTIDAD_NO_DISPONIBLE\",\"mensaje\":\"No pudimos verificar la sesión. Reintenta.\"}";return exchange.getResponse().writeWith(Mono.just(exchange.getResponse().bufferFactory().wrap(json.getBytes(java.nio.charset.StandardCharsets.UTF_8))));}));
 }
}
