package pe.edu.untels.practia.evaluacion;
import java.util.*;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.springframework.transaction.*;
import org.springframework.transaction.support.*;
import org.springframework.security.oauth2.jwt.Jwt;
import pe.edu.untels.practia.evaluacion.application.usecase.*;
import pe.edu.untels.practia.evaluacion.application.port.ElegibilidadAsignacionPort;
import pe.edu.untels.practia.evaluacion.domain.model.AsignacionCalificador;
import pe.edu.untels.practia.evaluacion.domain.repository.AsignacionCalificadorRepository;
import pe.edu.untels.practia.evaluacion.interfaces.rest.AsignacionCalificadorController;
class AsignarCalificadorTest {
 final UUID exp=UUID.randomUUID(),school=UUID.randomUUID(),student=UUID.randomUUID(),actor=UUID.randomUUID(),teacher=UUID.randomUUID(),clave=UUID.randomUUID(),deriv=UUID.randomUUID();
 final AsignacionCalificadorRepository repo=mock(AsignacionCalificadorRepository.class);final ElegibilidadAsignacionPort port=mock(ElegibilidadAsignacionPort.class);
 static class TestTx extends AbstractPlatformTransactionManager{protected Object doGetTransaction(){return new Object();}protected void doBegin(Object t,TransactionDefinition d){}protected void doCommit(DefaultTransactionStatus s){}protected void doRollback(DefaultTransactionStatus s){}}
 AsignarCalificadorUseCase.Contexto ctx(){return new AsignarCalificadorUseCase.Contexto(actor,school);}
 AsignarCalificadorUseCase.Comando cmd(){return new AsignarCalificadorUseCase.Comando(clave,teacher,2);}
 AsignarCalificadorUseCase service(){when(port.expediente(exp,"token")).thenReturn(new ElegibilidadAsignacionPort.Expediente(exp,student,school,deriv,2,"DERIVADO_COMISION"));when(port.docente(teacher,"token")).thenReturn(new ElegibilidadAsignacionPort.Docente(teacher,"Docente de prueba",school));return new AsignarCalificadorUseCase(repo,port,new TestTx());}
 AsignacionCalificador old(){return new AsignacionCalificador(clave,UUID.randomUUID(),exp,student,school,teacher,"Docente original",actor,deriv,2,Instant.now(),AsignacionCalificador.huella(exp,actor,teacher,2));}
 @Test void asignaDocenteConExpedienteEscuelaYResponsable(){var s=service();var r=s.ejecutar(ctx(),exp,"token",cmd());assertTrue(r.nuevo());assertEquals("DOCENTE_ASIGNADO",r.asignacion().estado());verify(repo).guardar(argThat(a->a.escuelaId().equals(school)&&a.estudianteId().equals(student)&&a.comisionId().equals(actor)&&a.derivacionId().equals(deriv)));}
 @Test void sinDerivacionNoAsigna(){var s=service();when(port.expediente(exp,"token")).thenReturn(new ElegibilidadAsignacionPort.Expediente(exp,student,school,null,1,"REQUISITOS_CONFORMES"));assertEquals(409,assertThrows(AsignacionException.class,()->s.ejecutar(ctx(),exp,"token",cmd())).status());verify(repo,never()).guardar(any());}
 @Test void otraEscuelaNoAccede(){var s=service();assertEquals(404,assertThrows(AsignacionException.class,()->s.ejecutar(new AsignarCalificadorUseCase.Contexto(actor,UUID.randomUUID()),exp,"token",cmd())).status());verify(repo,never()).guardar(any());}
 @Test void docenteAjenoNoSeAsigna(){var s=service();when(port.docente(teacher,"token")).thenReturn(new ElegibilidadAsignacionPort.Docente(teacher,"Ajeno",UUID.randomUUID()));assertEquals(404,assertThrows(AsignacionException.class,()->s.ejecutar(ctx(),exp,"token",cmd())).status());verify(repo,never()).guardar(any());}
 @Test void docenteInactivoOAusenteNoSeAsigna(){var s=service();when(port.docente(teacher,"token")).thenThrow(new AsignacionException(404,"DOCENTE_NO_DISPONIBLE","Fixture"));assertEquals(404,assertThrows(AsignacionException.class,()->s.ejecutar(ctx(),exp,"token",cmd())).status());verify(repo,never()).guardar(any());}
 @Test void falloDeDependenciaNoRegistraAsignacion(){var s=service();when(port.expediente(exp,"token")).thenThrow(new AsignacionException(503,"DEPENDENCIA_NO_DISPONIBLE","Fixture"));assertEquals(503,assertThrows(AsignacionException.class,()->s.ejecutar(ctx(),exp,"token",cmd())).status());verify(repo,never()).guardar(any());}
 @Test void versionObsoletaNoConsultaDocente(){var s=service();assertEquals(409,assertThrows(AsignacionException.class,()->s.ejecutar(ctx(),exp,"token",new AsignarCalificadorUseCase.Comando(clave,teacher,1))).status());verify(port,never()).docente(any(),any());}
 @Test void replayConservaNombreHistoricoSinRevalidarDocente(){var s=service();when(repo.buscar(exp,school)).thenReturn(Optional.of(old()));var r=s.ejecutar(ctx(),exp,"token",cmd());assertFalse(r.nuevo());assertEquals("Docente original",r.asignacion().docenteNombre());verify(port,never()).docente(any(),any());verify(repo,never()).guardar(any());}
 @Test void noReasignaNiPermiteOtraClave(){var s=service();when(repo.buscar(exp,school)).thenReturn(Optional.of(old()));assertEquals(409,assertThrows(AsignacionException.class,()->s.ejecutar(ctx(),exp,"token",new AsignarCalificadorUseCase.Comando(UUID.randomUUID(),teacher,2))).status());assertEquals(409,assertThrows(AsignacionException.class,()->s.ejecutar(ctx(),exp,"token",new AsignarCalificadorUseCase.Comando(clave,UUID.randomUUID(),2))).status());}
 @Test void otroActorNoReutilizaLaClave(){var s=service();when(repo.buscar(exp,school)).thenReturn(Optional.of(old()));assertEquals(409,assertThrows(AsignacionException.class,()->s.ejecutar(new AsignarCalificadorUseCase.Contexto(UUID.randomUUID(),school),exp,"token",cmd())).status());}
 @Test void relecturaBajoBloqueoEvitaSegundoRegistro(){var s=service();when(repo.buscar(exp,school)).thenReturn(Optional.empty(),Optional.of(old()));var r=s.ejecutar(ctx(),exp,"token",cmd());assertFalse(r.nuevo());verify(repo).bloquear(exp,school);verify(repo,never()).guardar(any());}
 @Test void entradaIncompletaNoConsultaServicios(){var s=service();assertEquals(400,assertThrows(AsignacionException.class,()->s.ejecutar(ctx(),exp,"token",new AsignarCalificadorUseCase.Comando(null,teacher,2))).status());verify(port,never()).expediente(any(),any());}
 @Test void contextoExigeComisionYEscuela(){for(String rol:List.of("SECRETARIA","DOCENTE","ESTUDIANTE")){var j=Jwt.withTokenValue("test").header("alg","none").subject(actor.toString()).claim("roles",List.of(rol)).claim("escuela_id",school.toString()).build();assertEquals(403,assertThrows(AsignacionException.class,()->AsignacionCalificadorController.contexto(j)).status());}var j=Jwt.withTokenValue("test").header("alg","none").subject(actor.toString()).claim("roles",List.of("COMISION")).build();assertThrows(AsignacionException.class,()->AsignacionCalificadorController.contexto(j));}
 @Test void consultarSinAsignacionNoInventaDocente(){var s=service();assertNull(s.consultar(ctx(),exp,"token").asignacion());verify(repo,never()).guardar(any());}
 @Test void consultaHistoricaConservaAsignacionTrasEmision(){var s=service();when(repo.buscar(exp,school)).thenReturn(Optional.of(old()));when(port.expediente(exp,"token")).thenThrow(new AsignacionException(409,"ESTADO_TERMINAL","Expediente emitido"));var r=s.consultar(ctx(),exp,"token");assertNotNull(r.asignacion());assertEquals(teacher,r.asignacion().docenteId());verify(port,never()).expediente(any(),any());verify(repo,never()).guardar(any());}
}
