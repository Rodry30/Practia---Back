package pe.edu.untels.practia.evaluacion.application.usecase;
import java.util.*;import java.time.Instant;import java.nio.charset.StandardCharsets;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;import org.springframework.transaction.support.TransactionTemplate;
import pe.edu.untels.practia.evaluacion.domain.model.*;
import pe.edu.untels.practia.evaluacion.domain.repository.ComunicacionObservacionesRepository;
import pe.edu.untels.practia.evaluacion.application.port.ArchivoInformePort;
@Service public class ComunicarObservacionesUseCase {
 private final ComunicacionObservacionesRepository repo;private final ArchivoInformePort archivos;private final TransactionTemplate tx;
 public ComunicarObservacionesUseCase(ComunicacionObservacionesRepository r,ArchivoInformePort a,PlatformTransactionManager m){repo=r;archivos=a;tx=new TransactionTemplate(m);}
 public record Contexto(UUID actor,UUID escuela){}
 public record Comando(UUID comunicacionId,UUID formalizacionId,String mensajeSecretaria,Boolean comunicacionConfirmada){}
 public record ComunicacionDto(UUID id,UUID formalizacionId,UUID secretariaId,Instant comunicadaEn,String mensajeSecretaria){static ComunicacionDto desde(ComunicacionObservaciones c){return c==null?null:new ComunicacionDto(c.id(),c.formalizacionId(),c.secretariaId(),c.comunicadaEn(),c.mensajeSecretaria());}}
 public record Detalle(FormalizarObservacionesUseCase.FormalizacionDto formalizacion,ComunicacionDto comunicacion,String estado){}
 public record Resumen(UUID expedienteId,UUID informeId,String nombrePdf,Instant formalizadaEn,Instant comunicadaEn,String estado){}
 public record Pagina(List<Resumen> observaciones,int pagina,int tamanio,boolean hayMas){}
 public record Resultado(ComunicacionDto comunicacion,boolean nuevo){}
 private AsignacionException ausente(){return new AsignacionException(404,"OBSERVACIONES_NO_DISPONIBLES","Las observaciones no están disponibles para tu cuenta.");}
 private ComunicacionObservacionesRepository.Fuente fuente(Contexto c,UUID exp,boolean estudiante){return repo.buscar(exp,c.escuela(),estudiante?c.actor():null).filter(f->!estudiante||f.comunicacion()!=null).orElseThrow(this::ausente);}
 public Detalle consultar(Contexto c,UUID exp,boolean estudiante){var f=fuente(c,exp,estudiante);return new Detalle(FormalizarObservacionesUseCase.FormalizacionDto.desde(f.formalizacion()),ComunicacionDto.desde(f.comunicacion()),f.estado());}
 public Pagina listar(Contexto c,boolean estudiante,boolean pendientes,int pagina,int tamanio){if(pagina<0||pagina>10000||tamanio<1||tamanio>50)throw new AsignacionException(400,"PAGINA_INVALIDA","Revisa la página solicitada.");var l=repo.listar(c.escuela(),estudiante?c.actor():null,pendientes,tamanio+1,pagina*tamanio);return new Pagina(l.stream().limit(tamanio).map(x->new Resumen(x.formalizacion().expedienteId(),x.formalizacion().informeId(),x.formalizacion().nombrePdf(),x.formalizacion().formalizadaEn(),x.comunicacion()==null?null:x.comunicacion().comunicadaEn(),x.estado())).toList(),pagina,tamanio,l.size()>tamanio);}
 private Resultado anterior(ComunicacionObservaciones old,Comando cmd,Contexto c,String huella){if(!old.id().equals(cmd.comunicacionId())||!old.secretariaId().equals(c.actor())||!old.huella().equals(huella))throw new AsignacionException(409,"YA_COMUNICADA","Esta formalización ya fue comunicada. Actualiza para consultar el registro.");return new Resultado(ComunicacionDto.desde(old),false);}
 public Resultado ejecutar(Contexto c,UUID exp,Comando cmd){
  var f=fuente(c,exp,false);
  if(cmd==null||cmd.comunicacionId()==null||cmd.formalizacionId()==null||!Boolean.TRUE.equals(cmd.comunicacionConfirmada()))throw new AsignacionException(400,"DATOS_INVALIDOS","Confirma la comunicación de las observaciones al estudiante.");
  String mensaje=cmd.mensajeSecretaria()==null?"":cmd.mensajeSecretaria().strip();if(mensaje.length()>2000)throw new AsignacionException(400,"MENSAJE_EXCESIVO","El mensaje de Secretaría puede tener hasta 2000 caracteres.");
  if(!f.formalizacion().id().equals(cmd.formalizacionId()))throw new AsignacionException(409,"FORMALIZACION_CAMBIO","Actualiza las observaciones antes de comunicarlas.");
  String huella=EnviarInformeUseCase.hash((cmd.formalizacionId()+"|"+c.actor()+"|"+mensaje.length()+":"+mensaje).getBytes(StandardCharsets.UTF_8));
  if(f.comunicacion()!=null)return anterior(f.comunicacion(),cmd,c,huella);
  if(!"OBSERVACIONES_FORMALIZADAS".equals(f.estado()))throw new AsignacionException(409,"ESTADO_NO_COMUNICABLE","Las observaciones deben estar formalizadas por la Comisión.");
  verificar(f);
  return tx.execute(status->{repo.bloquear(exp,c.escuela());var actual=fuente(c,exp,false);if(actual.comunicacion()!=null)return anterior(actual.comunicacion(),cmd,c,huella);if(!actual.formalizacion().id().equals(cmd.formalizacionId()))throw new AsignacionException(409,"FORMALIZACION_CAMBIO","Actualiza las observaciones antes de comunicarlas.");var comunicacion=new ComunicacionObservaciones(cmd.comunicacionId(),cmd.formalizacionId(),c.escuela(),c.actor(),Instant.now(),mensaje,huella);repo.guardar(comunicacion,actual.formalizacion());return new Resultado(ComunicacionDto.desde(comunicacion),true);});
 }
 public record Archivo(String nombre,byte[] contenido){}
 private byte[] verificar(ComunicacionObservacionesRepository.Fuente f){byte[] b=archivos.leer(f.rutaPdf());if(b.length!=f.formalizacion().tamanio()||!EnviarInformeUseCase.hash(b).equals(f.formalizacion().sha256()))throw new AsignacionException(503,"PDF_NO_DISPONIBLE","No pudimos verificar el PDF de observaciones. Reintenta en unos momentos.");return b;}
 public Archivo descargar(Contexto c,UUID exp,boolean estudiante){var f=fuente(c,exp,estudiante);return new Archivo(f.formalizacion().nombrePdf(),verificar(f));}
}
