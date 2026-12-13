package pe.edu.untels.practia.identidad.interfaces.rest;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.server.ResponseStatusException;
class DocentesTest {
 final UUID school=UUID.randomUUID();
 Jwt jwt(String rol){return Jwt.withTokenValue("test").header("alg","none").subject(UUID.randomUUID().toString()).claim("roles",List.of(rol)).claim("escuela_id",school.toString()).build();}
 @Test void escuelaProcedeDelTokenDeComision(){assertEquals(school,DocentesController.escuela(jwt("COMISION")));}
 @Test void otrosRolesNoConsultanDirectorio(){for(String rol:List.of("SECRETARIA","DOCENTE","ESTUDIANTE"))assertEquals(403,assertThrows(ResponseStatusException.class,()->DocentesController.escuela(jwt(rol))).getStatusCode().value());}
 @Test void paginaYBusquedaInvalidasNoEjecutanSQL(){var jdbc=mock(JdbcTemplate.class);var c=new DocentesController(jdbc);assertThrows(ResponseStatusException.class,()->c.listar(jwt("COMISION"),"",-1,20));assertThrows(ResponseStatusException.class,()->c.listar(jwt("COMISION"),"",0,51));assertThrows(ResponseStatusException.class,()->c.listar(jwt("COMISION"),"x".repeat(81),0,20));verifyNoInteractions(jdbc);}
}
