package pe.edu.untels.practia.evaluacion;
import java.util.*;import java.time.Instant;import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;import static org.mockito.Mockito.*;
import pe.edu.untels.practia.evaluacion.application.port.SeguimientoInformePort;
import pe.edu.untels.practia.evaluacion.application.usecase.*;
class ConsultarSeguimientoInformeTest {
 final UUID exp=UUID.randomUUID(),actor=UUID.randomUUID(),escuela=UUID.randomUUID(),informe=UUID.randomUUID();
 final SeguimientoInformePort port=mock(SeguimientoInformePort.class);final ConsultarSeguimientoInformeUseCase caso=new ConsultarSeguimientoInformeUseCase(port);
 @Test void revisionSinComunicarNoExponeResultadosInternos(){
  when(port.propio(exp,actor,escuela)).thenReturn(Optional.of(new SeguimientoInformePort.Informe(informe,"OBSERVACIONES_FORMALIZADAS","Docente")));
  when(port.historial(informe,201)).thenReturn(List.of(new SeguimientoInformePort.Hito(UUID.randomUUID(),"OBSERVADO_DOCENTE",Instant.now()),new SeguimientoInformePort.Hito(UUID.randomUUID(),"OBSERVACIONES_FORMALIZADAS",Instant.now())));
  var d=caso.consultar(exp,actor,escuela);assertEquals("EN_REVISION",d.estado());assertTrue(d.historial().stream().allMatch(h->h.estado().equals("EN_REVISION")));
 }
 @Test void noTitularNoAccedeAlHistorialAcademico(){
  assertEquals(404,assertThrows(AsignacionException.class,()->caso.consultar(exp,actor,escuela)).status());verify(port,never()).historial(any(),anyInt());
 }
}
