package pe.edu.untels.practia.notificaciones;
import java.util.*;import java.time.Instant;import org.junit.jupiter.api.Test;import static org.junit.jupiter.api.Assertions.*;import static org.mockito.Mockito.*;
import org.springframework.jdbc.core.JdbcTemplate;import org.springframework.web.server.ResponseStatusException;
import pe.edu.untels.practia.notificaciones.infrastructure.messaging.AvisosConsumer;
import pe.edu.untels.practia.notificaciones.application.usecase.NotificacionesService;
class AvisosTest {
 @Test void rechazaDestinosExternosYDifusionDeAvisosPersonales(){var id=UUID.randomUUID();for(String destino:List.of("https://externo.invalid","//externo.invalid","/secretaria/expedientes"))assertThrows(IllegalArgumentException.class,()->AvisosConsumer.validar(new AvisosConsumer.Sobre(id,"Prueba",id,Instant.now(),List.of(new AvisosConsumer.Aviso("ESTUDIANTE",id,"Título","Contenido",destino)))));assertThrows(IllegalArgumentException.class,()->AvisosConsumer.validar(new AvisosConsumer.Sobre(id,"Prueba",id,Instant.now(),List.of(new AvisosConsumer.Aviso("ESTUDIANTE",null,"Título","Contenido","/constancias/"+id)))));}
 @Test void admiteBandejaDeEscuelaYEnlacePersonal(){var id=UUID.randomUUID();assertDoesNotThrow(()->AvisosConsumer.validar(new AvisosConsumer.Sobre(id,"Prueba",id,Instant.now(),List.of(new AvisosConsumer.Aviso("SECRETARIA",null,"Título","Contenido","/secretaria/expedientes/"+id),new AvisosConsumer.Aviso("DOCENTE",id,"Título","Contenido","/docente/informes/"+id)))));}
 @Test void noPermiteMarcarAvisoAjeno(){var jdbc=mock(JdbcTemplate.class);var service=new NotificacionesService(jdbc);var c=new NotificacionesService.Contexto(UUID.randomUUID(),UUID.randomUUID(),"DOCENTE");assertEquals(404,assertThrows(ResponseStatusException.class,()->service.leer(c,UUID.randomUUID())).getStatusCode().value());verify(jdbc,never()).update(anyString(),any(Object[].class));}
}
