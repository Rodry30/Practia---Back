package pe.edu.untels.practia.expedientes.application.usecase;
import java.util.*;
import java.time.Instant;
import java.nio.charset.StandardCharsets;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.*;
import org.springframework.transaction.PlatformTransactionManager;
import pe.edu.untels.practia.expedientes.application.dto.*;
import pe.edu.untels.practia.expedientes.application.port.ArchivoSolicitudPort;
import pe.edu.untels.practia.expedientes.domain.model.SolicitudConstancia;
import pe.edu.untels.practia.expedientes.domain.repository.SolicitudRepository;
@Service public class PresentarSolicitudUseCase {
 private final SolicitudRepository repo;private final ArchivoSolicitudPort archivos;private final TransactionTemplate tx;
 public PresentarSolicitudUseCase(SolicitudRepository repo,ArchivoSolicitudPort archivos,PlatformTransactionManager manager){this.repo=repo;this.archivos=archivos;this.tx=new TransactionTemplate(manager);}
 public record Comando(UUID claveEnvio,String asunto,Boolean declaracion,String politicaVersion,List<AdjuntoSolicitud> adjuntos) {}
 public record Resultado(SolicitudRecibidaDto solicitud,boolean nuevo) {}
 public Resultado ejecutar(ContextoEstudiante ctx,Comando c) {
  if(c.claveEnvio()==null||c.asunto()==null||c.asunto().isBlank()||c.asunto().trim().length()>160||!Boolean.TRUE.equals(c.declaracion())||c.politicaVersion()==null||c.politicaVersion().length()>80)
   throw new SolicitudException(400,"DATOS_INVALIDOS","Completa el asunto (hasta 160 caracteres) y confirma la declaración de envío.");
  if(c.adjuntos()==null||c.adjuntos().isEmpty()||c.adjuntos().size()>10)throw new SolicitudException(400,"ADJUNTOS_INVALIDOS","Adjunta todos los requisitos de la solicitud.");
  if(c.adjuntos().stream().mapToLong(a->a.contenido().length).sum()>50L*1024*1024)throw new SolicitudException(413,"ENVIO_GRANDE","El envío completo admite hasta 50 MB.");
  String huella=huella(c);
  return tx.execute(status->{
   repo.bloquearEnvio(ctx.usuarioId(),ctx.escuelaId(),c.claveEnvio());
   var anterior=repo.porClave(ctx.usuarioId(),ctx.escuelaId(),c.claveEnvio());
   if(anterior.isPresent()){
    if(!anterior.get().huella().equals(huella))throw new SolicitudException(409,"CLAVE_REUTILIZADA","Este envío ya fue registrado con otros datos. Abre una nueva solicitud para cambiarlos.");
    return new Resultado(SolicitudRecibidaDto.desde(anterior.get()),false);
   }
   var politica=repo.politica(ctx.escuelaId()).orElseThrow(()->new SolicitudException(409,"POLITICA_NO_DISPONIBLE","Secretaría aún no configuró los requisitos de presentación de tu Escuela."));
   if(!politica.version().equals(c.politicaVersion()))throw new SolicitudException(409,"POLITICA_CAMBIO","La lista de requisitos cambió. Vuelve a abrir el formulario antes de enviar.");
   try{SolicitudConstancia.validarAdjuntos(c.adjuntos().stream().map(AdjuntoSolicitud::tipo).toList(),politica);}catch(IllegalArgumentException e){throw new SolicitudException(400,"REQUISITOS_INCOMPLETOS",e.getMessage());}
   UUID id=UUID.randomUUID();
   TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization(){@Override public void afterCompletion(int completion){if(completion==STATUS_ROLLED_BACK)archivos.eliminarEnvioRevertido(id);}});
   var docs=new ArrayList<SolicitudConstancia.Documento>();
   for(var a:c.adjuntos()) {UUID doc=UUID.randomUUID();String ref=archivos.guardar(id,doc,a.contenido());docs.add(new SolicitudConstancia.Documento(doc,a.tipo(),a.nombre(),a.contenido().length,a.sha256(),ref));}
   var solicitud=new SolicitudConstancia(id,repo.siguienteNumero(ctx.escuelaId()),ctx.usuarioId(),ctx.escuelaId(),"PRESENTADO",Instant.now(),c.asunto().trim(),politica.version(),c.claveEnvio(),huella,docs);
   repo.guardar(solicitud);
   return new Resultado(SolicitudRecibidaDto.desde(solicitud),true);
  });
 }
 public static String huella(Comando c){
  // Longitudes prefijadas evitan ambigüedad de delimitadores; el orden de archivos no cambia el envío.
  StringBuilder b=new StringBuilder();
  for(String value:List.of(c.asunto().trim(),c.politicaVersion(),String.valueOf(c.declaracion())))b.append(value.length()).append(':').append(value);
  c.adjuntos().stream().sorted(Comparator.comparing(AdjuntoSolicitud::tipo,Comparator.nullsFirst(Comparator.naturalOrder()))).forEach(a->{for(String value:List.of(a.tipo()==null?"":a.tipo(),a.nombre(),a.sha256()))b.append(value.length()).append(':').append(value);});
  return AdjuntoSolicitud.hash(b.toString().getBytes(StandardCharsets.UTF_8));
 }
}
