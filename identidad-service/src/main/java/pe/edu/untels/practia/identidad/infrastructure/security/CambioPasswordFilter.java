package pe.edu.untels.practia.identidad.infrastructure.security;
import java.io.IOException;import java.util.Set;
import jakarta.servlet.*;import jakarta.servlet.http.*;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
public class CambioPasswordFilter extends OncePerRequestFilter {
 protected void doFilterInternal(HttpServletRequest req,HttpServletResponse res,FilterChain chain)throws IOException,ServletException {
  var auth=SecurityContextHolder.getContext().getAuthentication();
  if(auth instanceof JwtAuthenticationToken token&&Boolean.TRUE.equals(token.getToken().getClaim("cambiar_password"))&&!Set.of("/api/auth/me","/api/auth/password","/api/auth/sesion").contains(req.getRequestURI())){res.setStatus(403);res.setContentType("application/json");res.setCharacterEncoding("UTF-8");res.setHeader("Cache-Control","no-store");res.getWriter().write("{\"codigo\":\"CAMBIO_PASSWORD_REQUERIDO\",\"mensaje\":\"Debes cambiar tu contraseña antes de continuar.\"}");return;}chain.doFilter(req,res);
 }
}
