package pe.edu.untels.practia.expedientes.interfaces.rest;
import java.util.*;
import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.http.*;
import org.springframework.core.io.InputStreamResource;
import pe.edu.untels.practia.expedientes.domain.model.SolicitudConstancia;
import pe.edu.untels.practia.expedientes.domain.repository.SolicitudRepository;
import pe.edu.untels.practia.expedientes.application.dto.*;
import pe.edu.untels.practia.expedientes.application.port.ArchivoSolicitudPort;
import pe.edu.untels.practia.expedientes.application.usecase.*;
@RestController @RequestMapping("/api/expedientes/solicitudes")
public class SolicitudesController {
 private final PresentarSolicitudUseCase presentar;private final SolicitudRepository repo;private final ArchivoSolicitudPort archivos;
 public SolicitudesController(PresentarSolicitudUseCase presentar,SolicitudRepository repo,ArchivoSolicitudPort archivos){this.presentar=presentar;this.repo=repo;this.archivos=archivos;}
 public record Datos(UUID claveEnvio,String asunto,Boolean declaracion,String politicaVersion,List<String> tipos) {}
 public static ContextoEstudiante contexto(Jwt jwt){try{
  if(jwt==null||!jwt.getClaimAsStringList("roles").contains("ESTUDIANTE"))throw new IllegalArgumentException();
  return new ContextoEstudiante(UUID.fromString(jwt.getSubject()),UUID.fromString(jwt.getClaimAsString("escuela_id")));
 }catch(IllegalArgumentException|NullPointerException e){throw new SolicitudException(403,"SIN_ACCESO","No tienes acceso a esta operación.");}}
 @GetMapping("/politica") public ResponseEntity<SolicitudConstancia.Politica> politica(@AuthenticationPrincipal Jwt jwt){var ctx=contexto(jwt);return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(repo.politica(ctx.escuelaId()).orElseThrow(()->new SolicitudException(409,"POLITICA_NO_DISPONIBLE","La Escuela aún no configuró los requisitos de presentación.")));}
 @PostMapping(consumes=MediaType.MULTIPART_FORM_DATA_VALUE) public ResponseEntity<SolicitudRecibidaDto> presentar(@AuthenticationPrincipal Jwt jwt,@RequestPart("datos") Datos datos,@RequestPart("archivos") List<MultipartFile> files)throws IOException{
  var ctx=contexto(jwt);
  if(datos.tipos()==null||datos.tipos().size()!=files.size()||files.size()>10)throw new SolicitudException(400,"ADJUNTOS_INVALIDOS","Cada archivo debe corresponder a un requisito.");
  if(files.stream().mapToLong(MultipartFile::getSize).sum()>50L*1024*1024)throw new SolicitudException(413,"ENVIO_GRANDE","El envío completo admite hasta 50 MB.");
  List<AdjuntoSolicitud> adjuntos=new ArrayList<>();
  for(int i=0;i<files.size();i++){var f=files.get(i);if(f.getSize()>10*1024*1024)throw new SolicitudException(413,"ARCHIVO_GRANDE","Cada PDF puede ocupar hasta 10 MB.");adjuntos.add(AdjuntoSolicitud.pdf(datos.tipos().get(i),f.getOriginalFilename(),f.getBytes()));}
  var result=presentar.ejecutar(ctx,new PresentarSolicitudUseCase.Comando(datos.claveEnvio(),datos.asunto(),datos.declaracion(),datos.politicaVersion(),adjuntos));
  return ResponseEntity.status(result.nuevo()?201:200).location(URI.create("/api/expedientes/solicitudes/"+result.solicitud().id())).cacheControl(CacheControl.noStore()).body(result.solicitud());
 }
 private SolicitudConstancia propia(UUID id,ContextoEstudiante c){return repo.propia(id,c.usuarioId(),c.escuelaId()).orElseThrow(()->new SolicitudException(404,"SOLICITUD_NO_DISPONIBLE","La solicitud no está disponible."));}
 @GetMapping("/{id}") public ResponseEntity<SolicitudRecibidaDto> recibo(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID id){return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(SolicitudRecibidaDto.desde(propia(id,contexto(jwt))));}
 @GetMapping("/{id}/documentos/{documentoId}") public ResponseEntity<InputStreamResource> documento(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID id,@PathVariable UUID documentoId){
  var s=propia(id,contexto(jwt));var d=s.documentos().stream().filter(x->x.id().equals(documentoId)).findFirst().orElseThrow(()->new SolicitudException(404,"DOCUMENTO_NO_DISPONIBLE","El documento no está disponible."));
  return ResponseEntity.ok().cacheControl(CacheControl.noStore()).contentType(MediaType.APPLICATION_PDF).contentLength(d.tamanio()).header(HttpHeaders.CONTENT_DISPOSITION,ContentDisposition.attachment().filename(d.nombre(),StandardCharsets.UTF_8).build().toString()).header("X-Content-Type-Options","nosniff").body(new InputStreamResource(archivos.abrir(d.archivoRef())));
 }
}
