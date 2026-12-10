package pe.edu.untels.practia.gateway.config;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.route.*;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.*;
@Configuration
public class RoutesConfig {
    @Bean RouteLocator routes(RouteLocatorBuilder builder,
      @Value("${IDENTIDAD_URL:http://localhost:8081}") String identidad,
      @Value("${EXPEDIENTES_URL:http://localhost:8082}") String expedientes,
      @Value("${EVALUACION_URL:http://localhost:8083}") String evaluacion,
      @Value("${NOTIFICACIONES_URL:http://localhost:8084}") String notificaciones) {
        return builder.routes()
          .route("identidad",r -> r.path("/api/auth/**","/api/identidad/**").uri(identidad))
          .route("expedientes",r -> r.path("/api/expedientes/**").uri(expedientes))
          .route("evaluacion",r -> r.path("/api/evaluacion/**").uri(evaluacion))
          .route("notificaciones",r -> r.path("/api/notificaciones/**").uri(notificaciones)).build();
    }
}
