package pe.edu.untels.practia.evaluacion.application.usecase;
import java.util.*;import java.time.Instant;import java.nio.charset.StandardCharsets;
import org.springframework.stereotype.Service;import org.springframework.transaction.PlatformTransactionManager;import org.springframework.transaction.support.TransactionTemplate;
import pe.edu.untels.practia.evaluacion.domain.model.*;import pe.edu.untels.practia.evaluacion.domain.repository.*;import pe.edu.untels.practia.evaluacion.application.port.ArchivoInformePort;
@Service public class RemitirSubsanacionUseCase {
 private final RemisionSubsanacionRepository repo;private final SubsanacionInformeRepository informes;private final ArchivoInformePort archivos;private final TransactionTemplate tx;
 public RemitirSubsanacionUseCase(RemisionSubsanacionRepository r,SubsanacionInformeRepository i,ArchivoInformePort a,PlatformTransactionManager m){repo=r;informes=i;archivos=a;tx=new TransactionTemplate(m);}
 public record Contexto(UUID actor,UUID escuela){}
 public record Comando(UUID remisionId,UUID subsanacionId,UUID versionId,String nota,Boolean confirmada){}
 public record Cargo(UUID id,UUID subsanacionId,UUID versionId,UUID docenteId,String destino,UUID actorId,Instant remitidaEn,String nota){static Cargo desde(RemisionSubsanacion r){return r==null?null:new Cargo(r.id(),r.subsanacionId(),r.versionId(),r.docenteId(),r.destino(),r.actorId(),r.remitidaEn(),r.nota());}}
 public record Resumen(UUID expedienteId,UUID subsanacionId,SubsanarInformeUseCase.VersionDto version,String docenteNombre,String estado){}
 public record Consulta(Resumen subsanacion,Cargo envioComision,Cargo envioDocente){}
 public record Pagina(List<Resumen> subsanaciones,int pagina,int tamanio,boolean hayMas){}
 public record Resultado(Cargo remision,boolean nuevo){}
 private AsignacionException ausente(){return new AsignacionException(404,"SUBSANACION_NO_DISPONIBLE","La subsanación no está disponible para tu cuenta.");}
 private SubsanacionInformeRepository.Informe informe(Contexto c,UUID exp,boolean docente){var i=informes.informe(exp,c.escuela(),null).orElseThrow(this::ausente);if(docente&&!i.docenteId().equals(c.actor()))throw ausente();return i;}
 private Resumen resumen(RemisionSubsanacionRepository.Fuente f){return new Resumen(f.expedienteId(),f.subsanacion().id(),SubsanarInformeUseCase.VersionDto.desde(f.version()),f.subsanacion().docenteNombre(),f.estado());}
 public Consulta consultar(Contexto c,UUID exp,boolean alDocente){informe(c,exp,false);var found=repo.ultima(exp,c.escuela());if(found.isEmpty())return new Consulta(null,null,null);var f=found.get();var secretaria=repo.buscar(f.subsanacion().id(),"COMISION");if(alDocente&&secretaria.isEmpty())return new Consulta(null,null,null);return new Consulta(resumen(f),secretaria.map(Cargo::desde).orElse(null),repo.buscar(f.subsanacion().id(),"DOCENTE").map(Cargo::desde).orElse(null));}
 public Pagina listar(Contexto c,boolean alDocente,int pagina,int tamanio){if(pagina<0||pagina>10000||tamanio<1||tamanio>50)throw new AsignacionException(400,"PAGINA_INVALIDA","Revisa la página solicitada.");var l=repo.pendientes(c.escuela(),alDocente,tamanio+1,pagina*tamanio);return new Pagina(l.stream().limit(tamanio).map(this::resumen).toList(),pagina,tamanio,l.size()>tamanio);}
 private Resultado anterior(RemisionSubsanacion r,Comando cmd,Contexto c,String huella){if(!r.id().equals(cmd.remisionId())||!r.actorId().equals(c.actor())||!r.huella().equals(huella))throw new AsignacionException(409,"YA_REMITIDA","La versión ya fue remitida en esta etapa. Actualiza para consultar el cargo.");return new Resultado(Cargo.desde(r),false);}
 public Resultado ejecutar(Contexto c,UUID exp,boolean alDocente,Comando cmd){
  var i=informe(c,exp,false);
  if(cmd==null||cmd.remisionId()==null||cmd.subsanacionId()==null||cmd.versionId()==null||!Boolean.TRUE.equals(cmd.confirmada()))throw new AsignacionException(400,"DATOS_INVALIDOS","Confirma la remisión de la versión corregida.");
  String nota=cmd.nota()==null?"":cmd.nota().strip();if(nota.length()>2000)throw new AsignacionException(400,"NOTA_EXCESIVA","La nota puede tener hasta 2000 caracteres.");
  String destino=alDocente?"DOCENTE":"COMISION";String huella=EnviarInformeUseCase.hash((cmd.subsanacionId()+"|"+cmd.versionId()+"|"+c.actor()+"|"+destino+"|"+nota.length()+":"+nota).getBytes(StandardCharsets.UTF_8));
  var old=repo.buscar(cmd.subsanacionId(),destino);if(old.isPresent()){if(!old.get().informeId().equals(i.id())||!old.get().escuelaId().equals(c.escuela()))throw ausente();return anterior(old.get(),cmd,c,huella);}
  var f=repo.ultima(exp,c.escuela()).orElseThrow(this::ausente);
  if(!f.subsanacion().id().equals(cmd.subsanacionId())||!f.version().id().equals(cmd.versionId()))throw new AsignacionException(409,"VERSION_CAMBIO","Actualiza la subsanación antes de remitir.");
  if(!f.subsanacion().docenteId().equals(i.docenteId()))throw new AsignacionException(409,"DOCENTE_CAMBIO","La asignación ya no coincide con la subsanación.");
  if(alDocente&&repo.buscar(cmd.subsanacionId(),"COMISION").isEmpty())throw new AsignacionException(409,"FALTA_REMISION_SECRETARIA","Primero Secretaría debe remitir la corrección a la Comisión.");
  String esperado=alDocente?"SUBSANACION_EN_COMISION":"SUBSANACION_PRESENTADA";if(!esperado.equals(f.estado()))throw new AsignacionException(409,"ESTADO_CAMBIO","La subsanación no está pendiente de esta remisión.");
  verificar(f.version());
  return tx.execute(status->{informes.bloquear(exp,c.escuela());var existente=repo.buscar(cmd.subsanacionId(),destino);if(existente.isPresent())return anterior(existente.get(),cmd,c,huella);var r=new RemisionSubsanacion(cmd.remisionId(),cmd.subsanacionId(),cmd.versionId(),i.id(),c.escuela(),i.docenteId(),destino,c.actor(),Instant.now(),nota,huella);repo.guardar(r,exp);return new Resultado(Cargo.desde(r),true);});
 }
 private byte[] verificar(SubsanacionInformeRepository.Version v){byte[] b=archivos.leer(v.ruta());if(b.length!=v.tamanio()||!EnviarInformeUseCase.hash(b).equals(v.sha256()))throw new AsignacionException(503,"ARCHIVO_NO_DISPONIBLE","No pudimos verificar la versión corregida.");return b;}
 public SubsanarInformeUseCase.Historial versiones(Contexto c,UUID exp,boolean docente){var i=informe(c,exp,docente);return new SubsanarInformeUseCase.Historial(repo.versiones(i.id(),docente).stream().map(SubsanarInformeUseCase.VersionDto::desde).toList());}
 public SubsanarInformeUseCase.Archivo descargar(Contexto c,UUID exp,UUID version,boolean docente){var i=informe(c,exp,docente);if(!repo.versionPermitida(i.id(),version,docente))throw ausente();var v=informes.version(version,i.id()).orElseThrow(this::ausente);return new SubsanarInformeUseCase.Archivo(v.nombre(),verificar(v));}
}
