package pe.edu.untels.practia.expedientes;
import java.util.*;import java.time.Instant;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;import static org.mockito.Mockito.*;
import pe.edu.untels.practia.expedientes.application.dto.*;
import pe.edu.untels.practia.expedientes.application.port.*;
import pe.edu.untels.practia.expedientes.application.usecase.*;
import pe.edu.untels.practia.expedientes.domain.model.*;
import pe.edu.untels.practia.expedientes.domain.repository.*;
class ConsultarSeguimientoSolicitudTest {
 final UUID exp=UUID.randomUUID(),actor=UUID.randomUUID(),escuela=UUID.randomUUID(),doc=UUID.randomUUID();
 final SolicitudRepository solicitudes=mock(SolicitudRepository.class);final RevisionAdministrativaRepository revisiones=mock(RevisionAdministrativaRepository.class);final SeguimientoSolicitudPort port=mock(SeguimientoSolicitudPort.class);
 final ConsultarSeguimientoSolicitudUseCase caso=new ConsultarSeguimientoSolicitudUseCase(solicitudes,revisiones,port);
 ContextoEstudiante ctx(){return new ContextoEstudiante(actor,escuela);}
 @Test void soloPropietarioConsultaHistorialYMotivosAdministrativos(){
  var s=new SolicitudConstancia(exp,"PRA-TEST",actor,escuela,"RECHAZADO",Instant.now(),"Solicitud","v1",UUID.randomUUID(),"hash",List.of(new SolicitudConstancia.Documento(doc,"RQ-01","pago.pdf",10,"hash","privado.pdf")));
  when(solicitudes.propia(exp,actor,escuela)).thenReturn(Optional.of(s));
  when(revisiones.buscar(exp)).thenReturn(Optional.of(RevisionAdministrativa.crear(UUID.randomUUID(),exp,UUID.randomUUID(),0,List.of(doc),List.of(new RevisionAdministrativa.Item(doc,false,"Recibo ilegible")))));
  when(port.historial(exp,actor,escuela,201)).thenReturn(List.of(new SeguimientoSolicitudPort.Hito(UUID.randomUUID(),"RECHAZADO",Instant.now())));
  var d=caso.consultar(ctx(),exp);assertEquals("Recibo ilegible",d.revision().items().getFirst().observacion());assertEquals("RQ-01",d.revision().items().getFirst().tipo());assertEquals(1,d.historial().size());
  verify(solicitudes,never()).guardar(any());verify(revisiones,never()).guardar(any(),any(),anyInt());
 }
 @Test void ajenoNoConsultaRevisionNiHistorial(){
  assertEquals(404,assertThrows(SolicitudException.class,()->caso.consultar(ctx(),exp)).status());verifyNoInteractions(revisiones,port);
 }
 @Test void paginaFiltradaPorIdentidadYEscuelaConLimite(){
  when(port.listar(actor,escuela,2,0)).thenReturn(List.of(new SeguimientoSolicitudPort.Resumen(exp,"PRA-1","Solicitud","PRESENTADO",Instant.now()),new SeguimientoSolicitudPort.Resumen(UUID.randomUUID(),"PRA-2","Solicitud","PRESENTADO",Instant.now())));
  var p=caso.listar(ctx(),0,1);assertTrue(p.hayMas());assertEquals(1,p.solicitudes().size());verify(port).listar(actor,escuela,2,0);
  assertEquals(400,assertThrows(SolicitudException.class,()->caso.listar(ctx(),-1,20)).status());assertEquals(400,assertThrows(SolicitudException.class,()->caso.listar(ctx(),0,51)).status());
 }
}
