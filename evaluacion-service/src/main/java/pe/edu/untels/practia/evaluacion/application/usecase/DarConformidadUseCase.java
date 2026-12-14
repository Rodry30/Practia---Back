package pe.edu.untels.practia.evaluacion.application.usecase;
import java.util.*;import java.time.Instant;import java.nio.charset.StandardCharsets;import org.springframework.stereotype.Service;import org.springframework.transaction.PlatformTransactionManager;import org.springframework.transaction.support.TransactionTemplate;
import pe.edu.untels.practia.evaluacion.domain.model.*;import pe.edu.untels.practia.evaluacion.domain.repository.*;import pe.edu.untels.practia.evaluacion.application.port.ArchivoInformePort;
@Service public class DarConformidadUseCase {
 private final EnvioInformeRepository envios;private final RevisionInformeRepository revisiones;private final ArchivoInformePort archivos;private final TransactionTemplate tx;
 public DarConformidadUseCase(EnvioInformeRepository e,RevisionInformeRepository r,ArchivoInformePort a,PlatformTransactionManager m){envios=e;revisiones=r;archivos=a;tx=new TransactionTemplate(m);}
 public record Contexto(UUID actor,UUID escuela){}
 public record Comando(UUID revisionId,UUID versionId,String comentario,Boolean confirmada){}
 private EnvioInforme entregado(Contexto c,UUID informe){return envios.buscarDocente(informe,c.actor(),c.escuela()).orElseThrow(()->new AsignacionException(404,"INFORME_NO_DISPONIBLE","El informe no está disponible para tu cuenta."));}
 private RevisarInformeUseCase.Resultado anterior(RevisionInforme r,Comando cmd,Contexto c,String huella){if(!"CONFORME".equals(r.resultado())||!r.id().equals(cmd.revisionId())||!r.docenteId().equals(c.actor())||!r.huella().equals(huella))throw new AsignacionException(409,"VERSION_REVISADA","Esta versión ya tiene un resultado de revisión. Actualiza para consultarlo.");return new RevisarInformeUseCase.Resultado(RevisarInformeUseCase.RevisionDto.desde(r),false);}
 public RevisarInformeUseCase.Resultado ejecutar(Contexto c,UUID informe,Comando cmd){
  var e=entregado(c,informe);
  if(cmd==null||cmd.revisionId()==null||cmd.versionId()==null||!Boolean.TRUE.equals(cmd.confirmada()))throw new AsignacionException(400,"DATOS_INVALIDOS","Confirma que revisaste el informe y no tienes observaciones pendientes.");
  String comentario=cmd.comentario()==null?"":cmd.comentario().strip();if(comentario.length()>2000)throw new AsignacionException(400,"COMENTARIO_EXCESIVO","El comentario puede tener hasta 2000 caracteres.");
  if(!e.versionId().equals(cmd.versionId()))throw new AsignacionException(409,"VERSION_CAMBIO","La versión no coincide con la última que recibiste. Actualiza antes de dar conformidad.");
  String huella=EnviarInformeUseCase.hash(("CONFORME|"+cmd.versionId()+"|"+c.actor()+"|"+comentario.length()+":"+comentario).getBytes(StandardCharsets.UTF_8));
  var old=revisiones.buscar(e.versionId());if(old.isPresent())return anterior(old.get(),cmd,c,huella);
  if(!"PENDIENTE_REVISION".equals(e.estado()))throw new AsignacionException(409,"ESTADO_NO_REVISABLE","El informe no está pendiente de revisión.");
  byte[] pdf=archivos.leer(e.ruta());if(pdf.length!=e.tamanio()||!EnviarInformeUseCase.hash(pdf).equals(e.sha256()))throw new AsignacionException(503,"ARCHIVO_NO_DISPONIBLE","No pudimos verificar el informe. No se registró la conformidad.");
  return tx.execute(status->{envios.bloquear(e.expedienteId(),c.escuela());var existente=revisiones.buscar(e.versionId());if(existente.isPresent())return anterior(existente.get(),cmd,c,huella);var actual=entregado(c,informe);if(!actual.versionId().equals(cmd.versionId())||!"PENDIENTE_REVISION".equals(actual.estado()))throw new AsignacionException(409,"VERSION_CAMBIO","El informe cambió. Actualiza antes de dar conformidad.");var r=new RevisionInforme(cmd.revisionId(),e.versionId(),c.actor(),comentario,Instant.now(),null,null,0,null,false,huella,"CONFORME");revisiones.guardarConformidad(r,informe,c.escuela());return new RevisarInformeUseCase.Resultado(RevisarInformeUseCase.RevisionDto.desde(r),true);});
 }
}
