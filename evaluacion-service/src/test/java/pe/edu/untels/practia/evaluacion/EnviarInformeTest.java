package pe.edu.untels.practia.evaluacion;
import java.util.*;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.springframework.transaction.*;
import org.springframework.transaction.support.*;
import pe.edu.untels.practia.evaluacion.application.usecase.*;
import pe.edu.untels.practia.evaluacion.application.port.*;
import pe.edu.untels.practia.evaluacion.domain.model.*;
import pe.edu.untels.practia.evaluacion.domain.repository.*;
class EnviarInformeTest {
 final UUID exp=UUID.randomUUID(),school=UUID.randomUUID(),actor=UUID.randomUUID(),teacher=UUID.randomUUID(),aid=UUID.randomUUID(),iid=UUID.randomUUID(),did=UUID.randomUUID(),key=UUID.randomUUID(),deriv=UUID.randomUUID();
 final AsignacionCalificadorRepository asignaciones=mock(AsignacionCalificadorRepository.class);final EnvioInformeRepository repo=mock(EnvioInformeRepository.class);final InformeOrigenPort origen=mock(InformeOrigenPort.class);final ArchivoInformePort files=mock(ArchivoInformePort.class);
 final byte[] pdf="%PDF-1.4 fixture %%EOF".getBytes();
 static class Tx extends AbstractPlatformTransactionManager {protected Object doGetTransaction(){return new Object();}protected void doBegin(Object t,TransactionDefinition d){}protected void doCommit(DefaultTransactionStatus s){}protected void doRollback(DefaultTransactionStatus s){}}
 EnviarInformeUseCase.Contexto ctx(){return new EnviarInformeUseCase.Contexto(actor,school);}
 EnviarInformeUseCase.Comando cmd(){return new EnviarInformeUseCase.Comando(key,aid,did);}
 EnvioInforme old(){return new EnvioInforme(key,iid,exp,school,teacher,aid,UUID.randomUUID(),did,actor,Instant.now(),"informe.pdf",pdf.length,EnviarInformeUseCase.hash(pdf),"archivo.pdf","PENDIENTE_REVISION");}
 EnviarInformeUseCase service(){when(asignaciones.buscar(exp,school)).thenReturn(Optional.of(new AsignacionCalificador(aid,iid,exp,UUID.randomUUID(),school,teacher,"Docente",actor,deriv,2,Instant.now(),"hash")));when(origen.consultar(exp,"token")).thenReturn(new InformeOrigenPort.Fuente(did,"informe.pdf",pdf.length,EnviarInformeUseCase.hash(pdf),school,deriv,2,"DERIVADO_COMISION"));when(origen.descargar(exp,did,"token")).thenReturn(pdf);when(files.guardar(eq(iid),any(),eq(pdf))).thenReturn("archivo.pdf");return new EnviarInformeUseCase(asignaciones,repo,origen,files,new Tx());}
 @Test void enviaOriginalAlDocenteAsignado(){var s=service();var r=s.ejecutar(ctx(),exp,"token",cmd());assertTrue(r.nuevo());assertEquals("PENDIENTE_REVISION",r.envio().estado());verify(repo).guardar(argThat(e->e.documentoOrigenId().equals(did)&&e.docenteId().equals(teacher)&&e.comisionId().equals(actor)&&e.sha256().equals(EnviarInformeUseCase.hash(pdf))));}
 @Test void integridadIncorrectaNoCreaArchivo(){var s=service();when(origen.descargar(exp,did,"token")).thenReturn("alterado".getBytes());assertEquals(409,assertThrows(AsignacionException.class,()->s.ejecutar(ctx(),exp,"token",cmd())).status());verifyNoInteractions(files);verify(repo,never()).guardar(any());}
 @Test void reintentoIdenticoNoDuplicaArchivo(){var s=service();when(repo.buscar(exp,school)).thenReturn(Optional.of(old()));assertFalse(s.ejecutar(ctx(),exp,"token",cmd()).nuevo());verifyNoInteractions(origen,files);verify(repo,never()).guardar(any());}
 @Test void falloSqlRetiraLaCopia(){var s=service();doThrow(new IllegalStateException("fixture")).when(repo).guardar(any());assertThrows(IllegalStateException.class,()->s.ejecutar(ctx(),exp,"token",cmd()));verify(files).eliminar("archivo.pdf");}
 @Test void docenteNoAsignadoNoDescarga(){var s=service();assertEquals(404,assertThrows(AsignacionException.class,()->s.descargar(new EnviarInformeUseCase.Contexto(UUID.randomUUID(),school),iid)).status());verifyNoInteractions(files);}
}
