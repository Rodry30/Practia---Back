package pe.edu.untels.practia.evaluacion.application.usecase;
import java.util.*;
import java.time.Instant;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import pe.edu.untels.practia.evaluacion.domain.model.AsignacionCalificador;
import pe.edu.untels.practia.evaluacion.domain.repository.AsignacionCalificadorRepository;
import pe.edu.untels.practia.evaluacion.application.port.ElegibilidadAsignacionPort;
@Service public class AsignarCalificadorUseCase {
 private final AsignacionCalificadorRepository repo;private final ElegibilidadAsignacionPort port;private final TransactionTemplate tx;
 public AsignarCalificadorUseCase(AsignacionCalificadorRepository repo,ElegibilidadAsignacionPort port,PlatformTransactionManager manager){this.repo=repo;this.port=port;tx=new TransactionTemplate(manager);}
 public record Contexto(UUID actorId,UUID escuelaId){public Contexto{Objects.requireNonNull(actorId);Objects.requireNonNull(escuelaId);}}
 public record Comando(UUID asignacionId,UUID docenteId,Integer versionExpedienteEsperada) {}
 public record AsignacionDto(UUID id,UUID informeId,UUID expedienteId,UUID docenteId,String docenteNombre,UUID comisionId,Instant creadoEn,String estado){static AsignacionDto desde(AsignacionCalificador a){return new AsignacionDto(a.id(),a.informeId(),a.expedienteId(),a.docenteId(),a.docenteNombre(),a.comisionId(),a.creadoEn(),"DOCENTE_ASIGNADO");}}
 public record Consulta(AsignacionDto asignacion) {}
 public record Resultado(AsignacionDto asignacion,boolean nuevo) {}
 private ElegibilidadAsignacionPort.Expediente elegible(Contexto ctx,UUID id,String token){var e=port.expediente(id,token);if(!e.id().equals(id)||!e.escuelaId().equals(ctx.escuelaId()))throw new AsignacionException(404,"EXPEDIENTE_NO_DISPONIBLE","El expediente no está disponible.");if(e.derivacionId()==null||!"DERIVADO_COMISION".equals(e.estado()))throw new AsignacionException(409,"EXPEDIENTE_NO_DERIVADO","El expediente debe estar derivado a la Comisión.");return e;}
 public Consulta consultar(Contexto c,UUID id,String token){var historica=repo.buscar(id,c.escuelaId());if(historica.isPresent())return new Consulta(AsignacionDto.desde(historica.get()));elegible(c,id,token);return new Consulta(null);}
 private Resultado anterior(AsignacionCalificador old,Contexto c,Comando cmd){if(!old.mismoEnvio(cmd.asignacionId(),c.actorId(),cmd.docenteId(),cmd.versionExpedienteEsperada()))throw new AsignacionException(409,"YA_ASIGNADO","Ya se registró un docente para este expediente. Actualiza para consultar la asignación.");return new Resultado(AsignacionDto.desde(old),false);}
 public Resultado ejecutar(Contexto ctx,UUID id,String token,Comando cmd){
  if(cmd==null||cmd.asignacionId()==null||cmd.docenteId()==null||cmd.versionExpedienteEsperada()==null||cmd.versionExpedienteEsperada()<0)throw new AsignacionException(400,"DATOS_INVALIDOS","Selecciona un docente y proporciona un identificador y versión válidos.");
  var e=elegible(ctx,id,token);var existente=repo.buscar(id,ctx.escuelaId());if(existente.isPresent())return anterior(existente.get(),ctx,cmd);
  if(e.version()!=cmd.versionExpedienteEsperada())throw new AsignacionException(409,"EXPEDIENTE_CAMBIO","El expediente cambió. Actualiza antes de asignar.");
  var docente=port.docente(cmd.docenteId(),token);
  if(!docente.id().equals(cmd.docenteId())||!docente.escuelaId().equals(ctx.escuelaId())||docente.nombre()==null||docente.nombre().isBlank()||docente.nombre().length()>255)throw new AsignacionException(404,"DOCENTE_NO_DISPONIBLE","Selecciona un docente activo de tu Escuela.");
  return tx.execute(status->{repo.bloquear(id,ctx.escuelaId());var old=repo.buscar(id,ctx.escuelaId());if(old.isPresent())return anterior(old.get(),ctx,cmd);
   var a=new AsignacionCalificador(cmd.asignacionId(),UUID.randomUUID(),id,e.estudianteId(),ctx.escuelaId(),docente.id(),docente.nombre(),ctx.actorId(),e.derivacionId(),e.version(),Instant.now(),AsignacionCalificador.huella(id,ctx.actorId(),docente.id(),cmd.versionExpedienteEsperada()));repo.guardar(a);return new Resultado(AsignacionDto.desde(a),true);
  });
 }
}
