package pe.edu.untels.practia.evaluacion;
import java.util.*;import java.time.Instant;import org.junit.jupiter.api.Test;import static org.junit.jupiter.api.Assertions.*;import static org.mockito.Mockito.*;
import org.springframework.jdbc.core.JdbcTemplate;import org.springframework.transaction.*;import org.springframework.transaction.support.*;
import pe.edu.untels.practia.evaluacion.application.usecase.*;import pe.edu.untels.practia.evaluacion.application.port.AnalisisIaPort;import pe.edu.untels.practia.evaluacion.domain.repository.*;import pe.edu.untels.practia.evaluacion.domain.model.EnvioInforme;
class RevisionAsistidaTest {
 final UUID informe=UUID.randomUUID(),version=UUID.randomUUID(),actor=UUID.randomUUID(),escuela=UUID.randomUUID(),analisis=UUID.randomUUID(),hallazgo=UUID.randomUUID();
 final EnvioInformeRepository envios=mock(EnvioInformeRepository.class);final RevisionInformeRepository revisiones=mock(RevisionInformeRepository.class);final AnalisisIaPort ia=mock(AnalisisIaPort.class);final JdbcTemplate jdbc=mock(JdbcTemplate.class);
 static class Tx extends AbstractPlatformTransactionManager {protected Object doGetTransaction(){return new Object();}protected void doBegin(Object t,TransactionDefinition d){}protected void doCommit(DefaultTransactionStatus s){}protected void doRollback(DefaultTransactionStatus s){}}
 final RevisionAsistidaUseCase caso=new RevisionAsistidaUseCase(envios,revisiones,ia,jdbc,new Tx());
 RevisionAsistidaUseCase.Contexto ctx(){return new RevisionAsistidaUseCase.Contexto(actor,escuela,"token");}
 void preparar(){when(envios.buscarDocente(informe,actor,escuela)).thenReturn(Optional.of(new EnvioInforme(UUID.randomUUID(),informe,UUID.randomUUID(),escuela,actor,UUID.randomUUID(),version,UUID.randomUUID(),UUID.randomUUID(),Instant.now(),"informe.pdf",20,"a".repeat(64),"privado.pdf","PENDIENTE_REVISION")));}
 @Test void otroDocenteNoConsultaAnalisis(){assertEquals(404,assertThrows(AsignacionException.class,()->caso.consultar(ctx(),informe)).status());verifyNoInteractions(ia,jdbc);}
 @Test void versionAntiguaNoSolicitaNiIncorpora(){preparar();assertEquals(409,assertThrows(AsignacionException.class,()->caso.solicitar(ctx(),informe,new RevisionAsistidaUseCase.Solicitud(UUID.randomUUID(),UUID.randomUUID(),true))).status());verifyNoInteractions(ia,jdbc);}
 @Test void hashDistintoBloqueaHallazgosSinGuardarBorrador(){preparar();when(ia.consultar(analisis,"token")).thenReturn(new AnalisisIaPort.Analisis(analisis,informe,version,1,"informe.pdf","b".repeat(64),"COMPLETADO","PRUEBA","modelo","generales-v1","revision-v1",1,null,Instant.now(),Instant.now(),List.of(new AnalisisIaPort.Hallazgo(hallazgo,"Claridad","Precisar objetivos","Pagina 1"))));assertEquals(409,assertThrows(AsignacionException.class,()->caso.seleccionar(ctx(),informe,new RevisionAsistidaUseCase.Seleccion(UUID.randomUUID(),analisis,version,List.of(hallazgo),"Texto revisado por docente",true))).status());verifyNoInteractions(jdbc);}
}
