package pe.edu.untels.practia.evaluacion.application.usecase;
import java.util.*;import java.time.Instant;import java.nio.charset.StandardCharsets;
import org.springframework.stereotype.Service;import org.springframework.transaction.PlatformTransactionManager;import org.springframework.transaction.support.TransactionTemplate;
import pe.edu.untels.practia.evaluacion.domain.model.*;import pe.edu.untels.practia.evaluacion.domain.repository.*;import pe.edu.untels.practia.evaluacion.application.port.ArchivoInformePort;
@Service public class SubsanarInformeUseCase {
 private final SubsanacionInformeRepository repo;private final ComunicacionObservacionesRepository comunicaciones;private final ArchivoInformePort archivos;private final TransactionTemplate tx;
 public SubsanarInformeUseCase(SubsanacionInformeRepository r,ComunicacionObservacionesRepository c,ArchivoInformePort a,PlatformTransactionManager m){repo=r;comunicaciones=c;archivos=a;tx=new TransactionTemplate(m);}
 public record Contexto(UUID actor,UUID escuela){}
 public record Comando(UUID subsanacionId,UUID comunicacionId,UUID versionObservadaId,String comentario,Boolean declaracion){}
 public record VersionDto(UUID id,int numero,String nombre,long tamanio,Instant creadaEn){static VersionDto desde(SubsanacionInformeRepository.Version v){return new VersionDto(v.id(),v.numero(),v.nombre(),v.tamanio(),v.creadaEn());}}
 public record SubsanacionDto(UUID id,UUID comunicacionId,UUID versionObservadaId,VersionDto version,UUID docenteId,String docenteNombre,Instant presentadaEn,String comentario){}
 public record Consulta(UUID comunicacionId,UUID versionObservadaId,int numeroVersionObservada,String estado,UUID docenteId,String docenteNombre,boolean puedeEnviar,SubsanacionDto subsanacion){}
 public record Resultado(SubsanacionDto subsanacion,boolean nuevo){}
 public record Historial(List<VersionDto> versiones){}
 private AsignacionException ausente(){return new AsignacionException(404,"INFORME_NO_DISPONIBLE","El informe no está disponible para tu cuenta.");}
 private SubsanacionInformeRepository.Informe informe(Contexto c,UUID exp,boolean estudiante){return repo.informe(exp,c.escuela(),estudiante?c.actor():null).orElseThrow(this::ausente);}
 private ComunicacionObservacionesRepository.Fuente comunicacion(Contexto c,UUID exp){return comunicaciones.buscar(exp,c.escuela(),c.actor()).filter(f->f.comunicacion()!=null).orElseThrow(()->new AsignacionException(409,"SIN_OBSERVACIONES_COMUNICADAS","Primero debe comunicarse una revisión con observaciones para poder subsanar."));}
 private SubsanacionDto dto(SubsanacionInforme s){var v=repo.version(s.versionNuevaId(),s.informeId()).orElseThrow(this::ausente);return new SubsanacionDto(s.id(),s.comunicacionId(),s.versionAnteriorId(),VersionDto.desde(v),s.docenteId(),s.docenteNombre(),s.presentadaEn(),s.comentario());}
 public Consulta consultar(Contexto c,UUID exp){var i=informe(c,exp,true);var f=comunicacion(c,exp);var v=repo.version(f.formalizacion().versionId(),i.id()).orElseThrow(this::ausente);var old=repo.buscar(f.comunicacion().id(),i.id());return new Consulta(f.comunicacion().id(),v.id(),v.numero(),i.estado(),i.docenteId(),i.docenteNombre(),"OBSERVACIONES_COMUNICADAS".equals(i.estado())&&old.isEmpty(),old.map(this::dto).orElse(null));}
 private Resultado anterior(SubsanacionInforme s,Comando cmd,Contexto c,String huella){if(!s.id().equals(cmd.subsanacionId())||!s.estudianteId().equals(c.actor())||!s.versionAnteriorId().equals(cmd.versionObservadaId())||!s.huella().equals(huella))throw new AsignacionException(409,"YA_SUBSANADA","Esta comunicación ya tiene una subsanación registrada. Actualiza para consultar el cargo.");return new Resultado(dto(s),false);}
 public Resultado ejecutar(Contexto c,UUID exp,Comando cmd,String nombre,byte[] pdf){
  var i=informe(c,exp,true);
  if(cmd==null||cmd.subsanacionId()==null||cmd.comunicacionId()==null||cmd.versionObservadaId()==null||!Boolean.TRUE.equals(cmd.declaracion()))throw new AsignacionException(400,"DATOS_INVALIDOS","Confirma el envío del informe corregido y la versión que subsanas.");
  String comentario=cmd.comentario()==null?"":cmd.comentario().strip();if(comentario.length()>2000)throw new AsignacionException(400,"COMENTARIO_EXCESIVO","El comentario puede tener hasta 2000 caracteres.");
  if(pdf==null||pdf.length==0)throw new AsignacionException(400,"INFORME_REQUERIDO","Adjunta únicamente el PDF del informe corregido.");
  String seguro=RevisarInformeUseCase.nombrePdf(nombre,pdf),hash=EnviarInformeUseCase.hash(pdf);
  String huella=EnviarInformeUseCase.hash((cmd.comunicacionId()+"|"+cmd.versionObservadaId()+"|"+c.actor()+"|"+comentario.length()+":"+comentario+"|"+seguro.length()+":"+seguro+"|"+hash).getBytes(StandardCharsets.UTF_8));
  var old=repo.buscar(cmd.comunicacionId(),i.id());if(old.isPresent())return anterior(old.get(),cmd,c,huella);
  var f=comunicacion(c,exp);if(!f.comunicacion().id().equals(cmd.comunicacionId())||!f.formalizacion().versionId().equals(cmd.versionObservadaId()))throw new AsignacionException(409,"OBSERVACIONES_CAMBIARON","Actualiza las observaciones antes de enviar la subsanación.");
  if(!"OBSERVACIONES_COMUNICADAS".equals(i.estado()))throw new AsignacionException(409,"ESTADO_NO_SUBSANABLE","El informe no está pendiente de subsanación.");
  String[] nuevaRuta={null};try{return tx.execute(status->{repo.bloquear(exp,c.escuela());var existente=repo.buscar(cmd.comunicacionId(),i.id());if(existente.isPresent())return anterior(existente.get(),cmd,c,huella);
   var actual=comunicacion(c,exp);if(!actual.comunicacion().id().equals(cmd.comunicacionId())||!actual.formalizacion().versionId().equals(cmd.versionObservadaId()))throw new AsignacionException(409,"OBSERVACIONES_CAMBIARON","Actualiza las observaciones antes de enviar la subsanación.");
   UUID vid=UUID.randomUUID();int numero=repo.siguienteNumero(i.id());nuevaRuta[0]=archivos.guardar(i.id(),vid,pdf);Instant ahora=Instant.now();
   var v=new SubsanacionInformeRepository.Version(vid,i.id(),numero,seguro,pdf.length,hash,nuevaRuta[0],ahora);
   var s=new SubsanacionInforme(cmd.subsanacionId(),cmd.comunicacionId(),i.id(),c.escuela(),c.actor(),cmd.versionObservadaId(),vid,i.docenteId(),i.docenteNombre(),ahora,comentario,huella);repo.guardar(s,v);
   return new Resultado(new SubsanacionDto(s.id(),s.comunicacionId(),s.versionAnteriorId(),VersionDto.desde(v),s.docenteId(),s.docenteNombre(),ahora,comentario),true);
  });}catch(RuntimeException ex){if(nuevaRuta[0]!=null)try{archivos.eliminar(nuevaRuta[0]);}catch(RuntimeException cleanup){ex.addSuppressed(cleanup);}throw ex;}
 }
 public Historial listar(Contexto c,UUID exp,boolean estudiante){var i=informe(c,exp,estudiante);return new Historial(repo.versiones(i.id()).stream().map(VersionDto::desde).toList());}
 public record Archivo(String nombre,byte[] contenido){}
 public Archivo descargar(Contexto c,UUID exp,UUID version,boolean estudiante){var i=informe(c,exp,estudiante);var v=repo.version(version,i.id()).orElseThrow(this::ausente);byte[] b=archivos.leer(v.ruta());if(b.length!=v.tamanio()||!EnviarInformeUseCase.hash(b).equals(v.sha256()))throw new AsignacionException(503,"ARCHIVO_NO_DISPONIBLE","No pudimos verificar la versión del informe.");return new Archivo(v.nombre(),b);}
}
