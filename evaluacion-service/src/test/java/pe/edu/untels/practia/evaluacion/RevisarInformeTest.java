package pe.edu.untels.practia.evaluacion;
import java.util.*;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.ArgumentCaptor;
import org.springframework.transaction.*;
import org.springframework.transaction.support.*;
import pe.edu.untels.practia.evaluacion.application.usecase.*;
import pe.edu.untels.practia.evaluacion.application.port.*;
import pe.edu.untels.practia.evaluacion.domain.model.*;
import pe.edu.untels.practia.evaluacion.domain.repository.*;
class RevisarInformeTest {
 final UUID iid=UUID.randomUUID(),escuela=UUID.randomUUID(),docente=UUID.randomUUID(),version=UUID.randomUUID(),clave=UUID.randomUUID(),exp=UUID.randomUUID();
 final EnvioInformeRepository envios=mock(EnvioInformeRepository.class);final RevisionInformeRepository repo=mock(RevisionInformeRepository.class);final ArchivoInformePort files=mock(ArchivoInformePort.class);
 final byte[] pdf="%PDF-1.4 observaciones firmadas fixture %%EOF".getBytes();
 static class Tx extends AbstractPlatformTransactionManager {protected Object doGetTransaction(){return new Object();}protected void doBegin(Object t,TransactionDefinition d){}protected void doCommit(DefaultTransactionStatus s){}protected void doRollback(DefaultTransactionStatus s){}}
 RevisarInformeUseCase.Contexto ctx(){return new RevisarInformeUseCase.Contexto(docente,escuela);}
 RevisarInformeUseCase.Comando cmd(){return new RevisarInformeUseCase.Comando(clave,version,"Ajustar conclusiones",true);}
 RevisarInformeUseCase service(){var e=new EnvioInforme(UUID.randomUUID(),iid,exp,escuela,docente,UUID.randomUUID(),version,UUID.randomUUID(),UUID.randomUUID(),Instant.now(),"original.pdf",10,"hash-original","original-inmutable.pdf","PENDIENTE_REVISION");when(envios.buscarDocente(iid,docente,escuela)).thenReturn(Optional.of(e));when(files.guardar(eq(iid),any(),eq(pdf))).thenReturn("observaciones.pdf");return new RevisarInformeUseCase(envios,repo,files,new Tx());}
 @Test void registraObservacionesSobreVersionSinAlterarOriginal(){var s=service();var r=s.ejecutar(ctx(),iid,cmd(),"firmadas.pdf",pdf);assertTrue(r.nuevo());assertEquals("OBSERVADO",r.revision().resultado());verify(repo).guardar(argThat(x->x.versionId().equals(version)&&x.docenteId().equals(docente)&&x.firmaDeclarada()&&x.ruta().equals("observaciones.pdf")),eq(iid),eq(escuela));verify(files,never()).eliminar(any());}
 @Test void exigeDeclaracionDeFirmaYPdfValido(){var s=service();assertEquals(400,assertThrows(AsignacionException.class,()->s.ejecutar(ctx(),iid,new RevisarInformeUseCase.Comando(clave,version,"Revisar",false),"firmadas.pdf",pdf)).status());assertEquals(415,assertThrows(AsignacionException.class,()->s.ejecutar(ctx(),iid,cmd(),"firmadas.pdf","texto plano".getBytes())).status());verifyNoInteractions(files);verify(repo,never()).guardar(any(),any(),any());}
 @Test void reintentoIdenticoNoDuplicaYNuevaClaveNoReemplaza(){var s=service();s.ejecutar(ctx(),iid,cmd(),"firmadas.pdf",pdf);var capture=ArgumentCaptor.forClass(RevisionInforme.class);verify(repo).guardar(capture.capture(),eq(iid),eq(escuela));when(repo.buscar(version)).thenReturn(Optional.of(capture.getValue()));assertFalse(s.ejecutar(ctx(),iid,cmd(),"firmadas.pdf",pdf).nuevo());assertEquals(409,assertThrows(AsignacionException.class,()->s.ejecutar(ctx(),iid,new RevisarInformeUseCase.Comando(UUID.randomUUID(),version,"Ajustar conclusiones",true),"firmadas.pdf",pdf)).status());verify(files,times(1)).guardar(any(),any(),any());}
 @Test void falloSqlRetiraSoloPdfNuevo(){var s=service();doThrow(new IllegalStateException("fixture")).when(repo).guardar(any(),any(),any());assertThrows(IllegalStateException.class,()->s.ejecutar(ctx(),iid,cmd(),"firmadas.pdf",pdf));verify(files).eliminar("observaciones.pdf");verify(files,never()).eliminar("original-inmutable.pdf");}
 @Test void otroDocenteNoPuedeRegistrarNiDescargar(){var s=service();var ajeno=new RevisarInformeUseCase.Contexto(UUID.randomUUID(),escuela);assertEquals(404,assertThrows(AsignacionException.class,()->s.ejecutar(ajeno,iid,cmd(),"firmadas.pdf",pdf)).status());assertEquals(404,assertThrows(AsignacionException.class,()->s.descargarDocente(ajeno,iid)).status());verifyNoInteractions(files);verify(repo,never()).guardar(any(),any(),any());}
}
