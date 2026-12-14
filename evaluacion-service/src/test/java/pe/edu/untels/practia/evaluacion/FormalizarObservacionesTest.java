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
class FormalizarObservacionesTest {
 final UUID exp=UUID.randomUUID(),iid=UUID.randomUUID(),escuela=UUID.randomUUID(),actor=UUID.randomUUID(),docente=UUID.randomUUID(),version=UUID.randomUUID(),revision=UUID.randomUUID(),clave=UUID.randomUUID();
 final EnvioInformeRepository envios=mock(EnvioInformeRepository.class);final RevisionInformeRepository revisiones=mock(RevisionInformeRepository.class);final FormalizacionObservacionesRepository repo=mock(FormalizacionObservacionesRepository.class);final ArchivoInformePort files=mock(ArchivoInformePort.class);
 final byte[] pdf="%PDF-1.4 Observaciones firmadas fixture %%EOF".getBytes();
 static class Tx extends AbstractPlatformTransactionManager {protected Object doGetTransaction(){return new Object();}protected void doBegin(Object t,TransactionDefinition d){}protected void doCommit(DefaultTransactionStatus s){}protected void doRollback(DefaultTransactionStatus s){}}
 FormalizarObservacionesUseCase.Contexto ctx(){return new FormalizarObservacionesUseCase.Contexto(actor,escuela);}
 FormalizarObservacionesUseCase.Comando cmd(){return new FormalizarObservacionesUseCase.Comando(clave,revision,version,"Nota administrativa",true);}
 FormalizarObservacionesUseCase service(){when(envios.buscarEntregado(exp,escuela)).thenReturn(Optional.of(new EnvioInforme(UUID.randomUUID(),iid,exp,escuela,docente,UUID.randomUUID(),version,UUID.randomUUID(),actor,Instant.now(),"original.pdf",10,"hash-original","original.pdf","OBSERVADO_DOCENTE")));when(revisiones.buscar(version)).thenReturn(Optional.of(new RevisionInforme(revision,version,docente,"Precisar conclusiones",Instant.now(),"firmadas.pdf","firmadas.pdf",pdf.length,EnviarInformeUseCase.hash(pdf),true,"huella-previa")));when(files.leer("firmadas.pdf")).thenReturn(pdf);return new FormalizarObservacionesUseCase(envios,revisiones,repo,files,new Tx());}
 @Test void formalizaRevisionConResponsableYFuenteIntacta(){var s=service();var r=s.ejecutar(ctx(),exp,cmd());assertTrue(r.nuevo());assertEquals("OBSERVACIONES_FORMALIZADAS",r.formalizacion().estado());verify(repo).guardar(argThat(f->f.comisionId().equals(actor)&&f.revisionId().equals(revision)&&f.observacionesDocente().equals("Precisar conclusiones")&&f.sha256().equals(EnviarInformeUseCase.hash(pdf))));verify(files,never()).guardar(any(),any(),any());verify(files,never()).eliminar(any());}
 @Test void exigeConfirmacionYRevisionDelDocente(){var s=service();assertEquals(400,assertThrows(AsignacionException.class,()->s.ejecutar(ctx(),exp,new FormalizarObservacionesUseCase.Comando(clave,revision,version,"",false))).status());when(revisiones.buscar(version)).thenReturn(Optional.empty());assertEquals(409,assertThrows(AsignacionException.class,()->s.ejecutar(ctx(),exp,cmd())).status());verify(repo,never()).guardar(any());}
 @Test void escuelaAjenaNoFormaliza(){var s=service();assertEquals(404,assertThrows(AsignacionException.class,()->s.ejecutar(new FormalizarObservacionesUseCase.Contexto(actor,UUID.randomUUID()),exp,cmd())).status());verify(repo,never()).guardar(any());verifyNoInteractions(files);}
 @Test void replayNoDuplicaYOtrosDatosNoReemplazan(){var s=service();s.ejecutar(ctx(),exp,cmd());var cap=ArgumentCaptor.forClass(FormalizacionObservaciones.class);verify(repo).guardar(cap.capture());when(repo.buscar(revision,escuela)).thenReturn(Optional.of(cap.getValue()));assertFalse(s.ejecutar(ctx(),exp,cmd()).nuevo());assertEquals(409,assertThrows(AsignacionException.class,()->s.ejecutar(ctx(),exp,new FormalizarObservacionesUseCase.Comando(clave,revision,version,"Nota distinta",true))).status());verify(files,times(1)).leer("firmadas.pdf");verify(repo,times(1)).guardar(any());}
 @Test void integridadDelPdfInvalidaImpideFormalizar(){var s=service();when(files.leer("firmadas.pdf")).thenReturn("alterado".getBytes());assertEquals(503,assertThrows(AsignacionException.class,()->s.ejecutar(ctx(),exp,cmd())).status());verify(repo,never()).guardar(any());}
}
