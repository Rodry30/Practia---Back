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
@Service public class FormalizarObservacionesUseCase {
 private final EnvioInformeRepository envios;private final RevisionInformeRepository revisiones;
 private final FormalizacionObservacionesRepository repo;private final ArchivoInformePort archivos;private final TransactionTemplate tx;
 public FormalizarObservacionesUseCase(EnvioInformeRepository e,RevisionInformeRepository r,FormalizacionObservacionesRepository f,ArchivoInformePort a,PlatformTransactionManager m){envios=e;revisiones=r;repo=f;archivos=a;tx=new TransactionTemplate(m);}
 public record Contexto(UUID actor,UUID escuela){}
 public record Comando(UUID formalizacionId,UUID revisionId,UUID versionId,String observacionComision,Boolean revisionConfirmada){}
 public record FormalizacionDto(UUID id,UUID revisionId,UUID versionId,UUID informeId,UUID expedienteId,UUID comisionId,Instant formalizadaEn,String observacionComision,String observacionesDocente,String nombrePdf,long tamanio,String estado){
  public static FormalizacionDto desde(FormalizacionObservaciones f){return new FormalizacionDto(f.id(),f.revisionId(),f.versionId(),f.informeId(),f.expedienteId(),f.comisionId(),f.formalizadaEn(),f.observacionComision(),f.observacionesDocente(),f.nombrePdf(),f.tamanio(),"OBSERVACIONES_FORMALIZADAS");}}
 public record Consulta(FormalizacionDto formalizacion){}
 public record Resultado(FormalizacionDto formalizacion,boolean nuevo){}
 private EnvioInforme expediente(Contexto c,UUID id){return envios.buscarEntregado(id,c.escuela()).orElseThrow(()->new AsignacionException(404,"INFORME_NO_DISPONIBLE","El informe no está disponible para tu Escuela."));}
 public Consulta consultar(Contexto c,UUID expediente){var e=expediente(c,expediente);var r=revisiones.buscar(e.versionId());return new Consulta(r.flatMap(v->repo.buscar(v.id(),c.escuela())).map(FormalizacionDto::desde).orElse(null));}
 private Resultado anterior(FormalizacionObservaciones old,Comando cmd,Contexto c,String huella){if(!old.id().equals(cmd.formalizacionId())||!old.comisionId().equals(c.actor())||!old.huella().equals(huella))throw new AsignacionException(409,"YA_FORMALIZADA","Esta revisión ya fue formalizada. Actualiza para consultar el registro.");return new Resultado(FormalizacionDto.desde(old),false);}
 public Resultado ejecutar(Contexto c,UUID expediente,Comando cmd){
  var e=expediente(c,expediente);
  if(cmd==null||cmd.formalizacionId()==null||cmd.revisionId()==null||cmd.versionId()==null||!Boolean.TRUE.equals(cmd.revisionConfirmada()))throw new AsignacionException(400,"DATOS_INVALIDOS","Confirma que revisaste las observaciones y su PDF antes de formalizar.");
  String nota=cmd.observacionComision()==null?"":cmd.observacionComision().strip();if(nota.length()>2000)throw new AsignacionException(400,"NOTA_EXCESIVA","La nota de la Comisión puede tener hasta 2000 caracteres.");
  if(!e.versionId().equals(cmd.versionId()))throw new AsignacionException(409,"VERSION_CAMBIO","La versión no coincide con la revisión recibida. Actualiza antes de formalizar.");
  var r=revisiones.buscar(e.versionId()).orElseThrow(()->new AsignacionException(409,"SIN_REVISION","El docente todavía no ha registrado una revisión con observaciones."));
  if(!"OBSERVADO".equals(r.resultado()))throw new AsignacionException(409,"REVISION_SIN_OBSERVACIONES","La revisión conforme sigue la validación de Comisión, no la formalización de observaciones.");
   if(!r.id().equals(cmd.revisionId())||!e.docenteId().equals(r.docenteId()))throw new AsignacionException(409,"REVISION_CAMBIO","La revisión no coincide con el docente y la versión recibidos.");
  String huella=EnviarInformeUseCase.hash((cmd.revisionId()+"|"+cmd.versionId()+"|"+c.actor()+"|"+nota.length()+":"+nota).getBytes(StandardCharsets.UTF_8));
  var old=repo.buscar(r.id(),c.escuela());if(old.isPresent())return anterior(old.get(),cmd,c,huella);
  if(!"OBSERVADO_DOCENTE".equals(e.estado()))throw new AsignacionException(409,"ESTADO_NO_FORMALIZABLE","El informe debe estar observado por el docente antes de formalizar.");
  if(!r.firmaDeclarada()||r.ruta()==null||r.nombre()==null||r.sha256()==null||r.tamanio()<1)throw new AsignacionException(409,"REVISION_INCOMPLETA","La revisión debe incluir el PDF con observaciones firmadas declaradas.");
  byte[] pdf=archivos.leer(r.ruta());if(pdf.length!=r.tamanio()||!EnviarInformeUseCase.hash(pdf).equals(r.sha256()))throw new AsignacionException(503,"PDF_NO_DISPONIBLE","No pudimos verificar el PDF de observaciones. No se formalizó la revisión.");
  return tx.execute(status->{envios.bloquear(e.expedienteId(),c.escuela());var existente=repo.buscar(r.id(),c.escuela());if(existente.isPresent())return anterior(existente.get(),cmd,c,huella);
   var f=new FormalizacionObservaciones(cmd.formalizacionId(),r.id(),r.versionId(),e.informeId(),e.expedienteId(),c.escuela(),c.actor(),Instant.now(),nota,r.observaciones(),r.nombre(),r.tamanio(),r.sha256(),huella);repo.guardar(f);return new Resultado(FormalizacionDto.desde(f),true);
  });
 }
}
