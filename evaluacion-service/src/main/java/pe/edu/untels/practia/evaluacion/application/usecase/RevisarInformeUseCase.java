package pe.edu.untels.practia.evaluacion.application.usecase;
import java.util.*;
import java.time.Instant;
import java.nio.charset.StandardCharsets;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import pe.edu.untels.practia.evaluacion.domain.model.*;
import pe.edu.untels.practia.evaluacion.domain.repository.*;
import pe.edu.untels.practia.evaluacion.application.port.ArchivoInformePort;
@Service public class RevisarInformeUseCase {
 private final EnvioInformeRepository envios;private final RevisionInformeRepository repo;private final ArchivoInformePort archivos;private final TransactionTemplate tx;
 public RevisarInformeUseCase(EnvioInformeRepository e,RevisionInformeRepository r,ArchivoInformePort a,PlatformTransactionManager m){envios=e;repo=r;archivos=a;tx=new TransactionTemplate(m);}
 public record Contexto(UUID actor,UUID escuela){}
 public record Comando(UUID revisionId,UUID versionId,String observaciones,Boolean firmaDeclarada,UUID incorporacionIaId){public Comando(UUID r,UUID v,String o,Boolean f){this(r,v,o,f,null);}}
 public record RevisionDto(UUID id,UUID versionId,UUID docenteId,String resultado,String observaciones,Instant creadaEn,String nombre,long tamanio,boolean firmaDeclarada){static RevisionDto desde(RevisionInforme r){return new RevisionDto(r.id(),r.versionId(),r.docenteId(),r.resultado(),r.observaciones(),r.creadaEn(),r.nombre(),r.tamanio(),r.firmaDeclarada());}}
 public record Consulta(EnviarInformeUseCase.EnvioDto informe,RevisionDto revision){}
 public record Resultado(RevisionDto revision,boolean nuevo){}
 private AsignacionException noDisponible(){return new AsignacionException(404,"INFORME_NO_DISPONIBLE","El informe no está disponible para tu cuenta.");}
 private EnvioInforme docente(Contexto c,UUID informe){return envios.buscarDocente(informe,c.actor(),c.escuela()).orElseThrow(this::noDisponible);}
 private Consulta consulta(EnvioInforme e){return new Consulta(EnviarInformeUseCase.EnvioDto.desde(e),repo.buscar(e.versionId()).map(RevisionDto::desde).orElse(null));}
 public Consulta consultarDocente(Contexto c,UUID informe){return consulta(docente(c,informe));}
 public Consulta consultarComision(Contexto c,UUID expediente){return consulta(envios.buscarEntregado(expediente,c.escuela()).orElseThrow(this::noDisponible));}
 public static String nombrePdf(String nombre,byte[] bytes){
  if(bytes==null||bytes.length==0)throw new AsignacionException(400,"PDF_REQUERIDO","Adjunta el PDF con las observaciones firmadas.");
  if(bytes.length>EnviarInformeUseCase.MAX_BYTES)throw new AsignacionException(413,"PDF_EXCESIVO","El PDF puede ocupar hasta 10 MB.");
  if(nombre==null||!nombre.toLowerCase(Locale.ROOT).endsWith(".pdf")||bytes.length<12||!new String(bytes,0,5,StandardCharsets.US_ASCII).equals("%PDF-")||!new String(bytes,Math.max(0,bytes.length-1024),Math.min(1024,bytes.length),StandardCharsets.ISO_8859_1).contains("%%EOF"))throw new AsignacionException(415,"PDF_INVALIDO","Adjunta un archivo PDF válido con extensión .pdf.");
  String seguro=nombre.replaceAll("[\\\\/\\p{Cntrl}\\\"]","_");if(seguro.length()>180)seguro=seguro.substring(0,176)+".pdf";return seguro;
 }
 private Resultado anterior(RevisionInforme r,Comando cmd,Contexto c,String huella){if(!r.id().equals(cmd.revisionId())||!r.docenteId().equals(c.actor())||!r.huella().equals(huella))throw new AsignacionException(409,"VERSION_REVISADA","Esta versión ya tiene una revisión registrada. Actualiza para consultarla.");return new Resultado(RevisionDto.desde(r),false);}
 public Resultado ejecutar(Contexto c,UUID informe,Comando cmd,String nombre,byte[] pdf){
  var e=docente(c,informe);
  if(cmd==null||cmd.revisionId()==null||cmd.versionId()==null||cmd.observaciones()==null||cmd.observaciones().strip().isEmpty()||cmd.observaciones().strip().length()>5000)throw new AsignacionException(400,"DATOS_INVALIDOS","Indica la versión y un resumen de observaciones de hasta 5000 caracteres.");
  if(!Boolean.TRUE.equals(cmd.firmaDeclarada()))throw new AsignacionException(400,"FIRMA_NO_DECLARADA","Confirma que el PDF contiene las observaciones firmadas.");
  if(!e.versionId().equals(cmd.versionId()))throw new AsignacionException(409,"VERSION_CAMBIO","La versión no coincide con el informe recibido. Actualiza antes de revisar.");
  String seguro=nombrePdf(nombre,pdf),resumen=cmd.observaciones().strip(),hash=EnviarInformeUseCase.hash(pdf);
  String huella=EnviarInformeUseCase.hash((cmd.versionId()+"|"+c.actor()+"|"+seguro.length()+":"+seguro+"|"+resumen.length()+":"+resumen+"|"+hash+(cmd.incorporacionIaId()==null?"":"|IA:"+cmd.incorporacionIaId())).getBytes(StandardCharsets.UTF_8));
  var old=repo.buscar(e.versionId());if(old.isPresent())return anterior(old.get(),cmd,c,huella);
  if(!"PENDIENTE_REVISION".equals(e.estado()))throw new AsignacionException(409,"ESTADO_NO_REVISABLE","El informe ya no está pendiente de esta revisión.");
  String[] nuevo={null};try{return tx.execute(status->{envios.bloquear(e.expedienteId(),c.escuela());var existing=repo.buscar(e.versionId());if(existing.isPresent())return anterior(existing.get(),cmd,c,huella);
   nuevo[0]=archivos.guardar(informe,UUID.randomUUID(),pdf);
   var revision=new RevisionInforme(cmd.revisionId(),e.versionId(),c.actor(),resumen,Instant.now(),seguro,nuevo[0],pdf.length,hash,true,huella);repo.guardar(revision,informe,c.escuela());if(cmd.incorporacionIaId()!=null)repo.vincularIa(e.versionId(),revision.id(),c.actor(),cmd.incorporacionIaId(),resumen);return new Resultado(RevisionDto.desde(revision),true);
  });}catch(RuntimeException ex){if(nuevo[0]!=null)try{archivos.eliminar(nuevo[0]);}catch(RuntimeException cleanup){ex.addSuppressed(cleanup);}throw ex;}
 }
 public record Archivo(String nombre,byte[] contenido){}
 private Archivo archivo(EnvioInforme e){var r=repo.buscar(e.versionId()).orElseThrow(()->new AsignacionException(404,"REVISION_NO_DISPONIBLE","Esta versión todavía no tiene un PDF de observaciones registrado."));if(!"OBSERVADO".equals(r.resultado())||r.ruta()==null)throw new AsignacionException(404,"SIN_PDF_OBSERVACIONES","Esta revisión no tiene un PDF de observaciones.");byte[] b=archivos.leer(r.ruta());if(b.length!=r.tamanio()||!EnviarInformeUseCase.hash(b).equals(r.sha256()))throw new AsignacionException(503,"ARCHIVO_NO_DISPONIBLE","No pudimos verificar el PDF de observaciones.");return new Archivo(r.nombre(),b);}
 public Archivo descargarDocente(Contexto c,UUID informe){return archivo(docente(c,informe));}
 public Archivo descargarComision(Contexto c,UUID expediente){return archivo(envios.buscarEntregado(expediente,c.escuela()).orElseThrow(this::noDisponible));}
}
