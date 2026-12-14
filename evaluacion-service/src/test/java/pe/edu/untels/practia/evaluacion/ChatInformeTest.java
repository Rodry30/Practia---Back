package pe.edu.untels.practia.evaluacion;
import java.util.*;import java.time.Instant;
import org.junit.jupiter.api.Test;import static org.junit.jupiter.api.Assertions.*;import static org.mockito.Mockito.*;
import org.springframework.transaction.*;import org.springframework.transaction.support.*;
import pe.edu.untels.practia.evaluacion.application.port.ChatInformePort;
import pe.edu.untels.practia.evaluacion.application.usecase.*;
class ChatInformeTest {
 final UUID exp=UUID.randomUUID(),escuela=UUID.randomUUID(),student=UUID.randomUUID(),teacher=UUID.randomUUID(),id=UUID.randomUUID(),informeId=UUID.randomUUID();
 final ChatInformePort repo=mock(ChatInformePort.class);final ChatInformePort.Informe informe=new ChatInformePort.Informe(informeId,exp,student,teacher,"Docente","informe.pdf");
 static class Tx extends AbstractPlatformTransactionManager {boolean revertida;protected Object doGetTransaction(){return new Object();}protected void doBegin(Object t,TransactionDefinition d){}protected void doCommit(DefaultTransactionStatus s){}protected void doRollback(DefaultTransactionStatus s){revertida=true;}}
 final Tx tx=new Tx();final ChatInformeUseCase caso=new ChatInformeUseCase(repo,tx);
 ChatInformeUseCase.Contexto ctx(){return new ChatInformeUseCase.Contexto(student,escuela,false);}
 void preparar(){when(repo.propio(exp,student,escuela,false)).thenReturn(Optional.of(informe));}
 @Test void ajenoNoConsultaMensajesNiEscribe(){assertEquals(404,assertThrows(AsignacionException.class,()->caso.consultar(ctx(),exp,null,null)).status());assertEquals(404,assertThrows(AsignacionException.class,()->caso.enviar(ctx(),exp,new ChatInformeUseCase.Comando(id,"Hola"))).status());verify(repo,never()).mensajes(any(),any(),any(),anyInt());verify(repo,never()).guardar(any(),any(),any(),any());}
 @Test void vacioExcesivoOControlNoSePersisten(){preparar();for(String texto:List.of("   ","x".repeat(2001),"hola\u0000")){assertEquals(400,assertThrows(AsignacionException.class,()->caso.enviar(ctx(),exp,new ChatInformeUseCase.Comando(id,texto))).status());}verify(repo,never()).bloquear(any(),any());verify(repo,never()).guardar(any(),any(),any(),any());}
 @Test void replayNoDuplicaYOtroContenidoConflicta(){preparar();var m=new ChatInformePort.Mensaje(id,informeId,student,1,"Hola",Instant.now());when(repo.guardar(id,informe,student,"Hola")).thenReturn(m);assertTrue(caso.enviar(ctx(),exp,new ChatInformeUseCase.Comando(id," Hola ")).nuevo());when(repo.mensaje(id)).thenReturn(Optional.of(m));assertFalse(caso.enviar(ctx(),exp,new ChatInformeUseCase.Comando(id,"Hola")).nuevo());assertEquals(409,assertThrows(AsignacionException.class,()->caso.enviar(ctx(),exp,new ChatInformeUseCase.Comando(id,"Distinto"))).status());verify(repo,times(1)).guardar(any(),any(),any(),any());}
 @Test void historialAcotadoOrdenadoYCursorValidado(){preparar();var h=new ArrayList<ChatInformePort.Mensaje>();for(int n=51;n>0;n--)h.add(new ChatInformePort.Mensaje(UUID.randomUUID(),informeId,teacher,n,"Mensaje",Instant.now()));when(repo.mensajes(informeId,null,null,51)).thenReturn(h);var r=caso.consultar(ctx(),exp,null,null);assertTrue(r.hayMas());assertEquals(50,r.mensajes().size());assertEquals(2,r.mensajes().getFirst().secuencia());assertFalse(r.mensajes().getFirst().propio());assertEquals("DOCENTE",r.mensajes().getFirst().rolRemitente());assertEquals(400,assertThrows(AsignacionException.class,()->caso.consultar(ctx(),exp,1L,2L)).status());}
 @Test void falloDePersistenciaRevierteLaTransaccion(){preparar();when(repo.guardar(id,informe,student,"Hola")).thenThrow(new IllegalStateException("fixture"));assertThrows(IllegalStateException.class,()->caso.enviar(ctx(),exp,new ChatInformeUseCase.Comando(id,"Hola")));assertTrue(tx.revertida);}
}
