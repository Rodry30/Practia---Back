package pe.edu.untels.practia.evaluacion.application.usecase;
import java.util.*;
import java.time.Instant;
import java.security.MessageDigest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import pe.edu.untels.practia.evaluacion.domain.model.*;
import pe.edu.untels.practia.evaluacion.domain.repository.*;
import pe.edu.untels.practia.evaluacion.application.port.*;
@Service public class EnviarInformeUseCase {
 public static final int MAX_BYTES=10*1024*1024;
 private final AsignacionCalificadorRepository asignaciones;private final EnvioInformeRepository repo;
 private final InformeOrigenPort origen;private final ArchivoInformePort archivos;private final TransactionTemplate tx;
 public EnviarInformeUseCase(AsignacionCalificadorRepository a,EnvioInformeRepository r,InformeOrigenPort o,ArchivoInformePort f,PlatformTransactionManager m){asignaciones=a;repo=r;origen=o;archivos=f;tx=new TransactionTemplate(m);}
 public record Contexto(UUID actor,UUID escuela){}
 public record Comando(UUID envioId,UUID asignacionId,UUID documentoOrigenId){}
 public record EnvioDto(UUID id,UUID informeId,UUID expedienteId,UUID docenteId,UUID versionId,
  UUID documentoOrigenId,Instant enviadoEn,String nombre,long tamanio,String estado,int numeroVersion){
  public static EnvioDto desde(EnvioInforme e){return new EnvioDto(e.id(),e.informeId(),e.expedienteId(),e.docenteId(),e.versionId(),e.documentoOrigenId(),e.enviadoEn(),e.nombre(),e.tamanio(),e.estado(),e.numeroVersion());}}
 public record Consulta(EnvioDto envio,InformeOrigenPort.Fuente fuente){}
 public record Resultado(EnvioDto envio,boolean nuevo){}
 public record Pagina(List<EnvioDto> informes,int pagina,int tamanio,boolean hayMas){}
 private AsignacionCalificador asignacion(Contexto c,UUID exp){return asignaciones.buscar(exp,c.escuela()).orElseThrow(()->new AsignacionException(409,"SIN_ASIGNACION","Primero asigna un docente calificador al expediente."));}
 private InformeOrigenPort.Fuente fuente(Contexto c,AsignacionCalificador a,String token){
  var f=origen.consultar(a.expedienteId(),token);
  if(!c.escuela().equals(f.escuelaId()))throw new AsignacionException(404,"NO_DISPONIBLE","El expediente no está disponible.");
  if(!"DERIVADO_COMISION".equals(f.estado())||!a.derivacionId().equals(f.derivacionId())||a.versionExpediente()!=f.version())throw new AsignacionException(409,"EXPEDIENTE_CAMBIO","El expediente cambió. Actualiza antes de enviarlo.");
  if(f.tamanio()<1||f.tamanio()>MAX_BYTES||f.nombre()==null||f.nombre().length()>255||f.sha256()==null||!f.sha256().matches("[a-f0-9]{64}"))throw new AsignacionException(409,"INFORME_NO_VALIDO","El archivo de origen no cumple las condiciones del informe.");return f;
 }
 public Consulta consultar(Contexto c,UUID exp,String token){var a=asignacion(c,exp);var old=repo.buscar(exp,c.escuela());return old.map(e->new Consulta(EnvioDto.desde(e),null)).orElseGet(()->new Consulta(null,fuente(c,a,token)));}
 private Resultado anterior(EnvioInforme e,Contexto c,Comando cmd){if(!e.id().equals(cmd.envioId())||!e.asignacionId().equals(cmd.asignacionId())||!e.documentoOrigenId().equals(cmd.documentoOrigenId())||!e.comisionId().equals(c.actor()))throw new AsignacionException(409,"YA_ENVIADO","El informe ya fue enviado. Actualiza para consultar el registro.");return new Resultado(EnvioDto.desde(e),false);}
 public Resultado ejecutar(Contexto c,UUID exp,String token,Comando cmd){
  if(cmd==null||cmd.envioId()==null||cmd.asignacionId()==null||cmd.documentoOrigenId()==null)throw new AsignacionException(400,"DATOS_INVALIDOS","Revisa los datos del envío.");
  var a=asignacion(c,exp);var old=repo.buscar(exp,c.escuela());if(old.isPresent())return anterior(old.get(),c,cmd);
  if(!a.id().equals(cmd.asignacionId()))throw new AsignacionException(409,"ASIGNACION_CAMBIO","Actualiza la asignación antes de enviar.");
  var f=fuente(c,a,token);if(!f.documentoId().equals(cmd.documentoOrigenId()))throw new AsignacionException(409,"DOCUMENTO_CAMBIO","Actualiza el documento antes de enviar.");
  byte[] contenido=origen.descargar(exp,f.documentoId(),token);
  if(contenido.length!=f.tamanio()||!hash(contenido).equals(f.sha256()))throw new AsignacionException(409,"INTEGRIDAD_INVALIDA","El archivo descargado no coincide con el documento registrado. No se envió el informe.");
  String[] nuevoArchivo={null};
  try{return tx.execute(status->{repo.bloquear(exp,c.escuela());var existente=repo.buscar(exp,c.escuela());if(existente.isPresent())return anterior(existente.get(),c,cmd);
   UUID version=UUID.randomUUID();nuevoArchivo[0]=archivos.guardar(a.informeId(),version,contenido);
   var e=new EnvioInforme(cmd.envioId(),a.informeId(),exp,c.escuela(),a.docenteId(),a.id(),version,f.documentoId(),c.actor(),Instant.now(),f.nombre(),f.tamanio(),f.sha256(),nuevoArchivo[0],"PENDIENTE_REVISION");
   repo.guardar(e);return new Resultado(EnvioDto.desde(e),true);
  });}catch(RuntimeException e){if(nuevoArchivo[0]!=null){try{archivos.eliminar(nuevoArchivo[0]);}catch(RuntimeException cleanup){e.addSuppressed(cleanup);}}throw e;}
 }
 public Pagina listar(Contexto c,int pagina,int tamanio){if(pagina<0||pagina>10000||tamanio<1||tamanio>50)throw new AsignacionException(400,"PAGINA_INVALIDA","Revisa la página solicitada.");var todos=repo.listarDocente(c.actor(),c.escuela(),tamanio+1,pagina*tamanio);return new Pagina(todos.stream().limit(tamanio).map(EnvioDto::desde).toList(),pagina,tamanio,todos.size()>tamanio);}
 public record Archivo(String nombre,byte[] contenido){}
 public Archivo descargar(Contexto c,UUID informe){var e=repo.buscarDocente(informe,c.actor(),c.escuela()).orElseThrow(()->new AsignacionException(404,"NO_DISPONIBLE","El informe no está disponible para tu cuenta."));var bytes=archivos.leer(e.ruta());if(bytes.length!=e.tamanio()||!hash(bytes).equals(e.sha256()))throw new AsignacionException(503,"ARCHIVO_NO_DISPONIBLE","No pudimos verificar el archivo. Comunícalo a la Comisión.");return new Archivo(e.nombre(),bytes);}
 public static String hash(byte[] b){try{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b));}catch(java.security.NoSuchAlgorithmException e){throw new IllegalStateException(e);}}
}
