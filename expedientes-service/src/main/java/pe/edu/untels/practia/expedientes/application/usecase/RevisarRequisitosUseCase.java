package pe.edu.untels.practia.expedientes.application.usecase;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;
import pe.edu.untels.practia.expedientes.application.dto.*;
import pe.edu.untels.practia.expedientes.domain.model.*;
import pe.edu.untels.practia.expedientes.domain.repository.*;
@Service public class RevisarRequisitosUseCase {
 private final DerivacionComisionRepository derivaciones;private final SolicitudRepository solicitudes;private final RevisionAdministrativaRepository revisiones;
 public RevisarRequisitosUseCase(SolicitudRepository solicitudes,RevisionAdministrativaRepository revisiones,DerivacionComisionRepository derivaciones){this.derivaciones=derivaciones;this.solicitudes=solicitudes;this.revisiones=revisiones;}
 public record Bandeja(List<RevisionAdministrativaRepository.Resumen> expedientes,int pagina,int tamanio,boolean hayMas) {}
 public record RevisionDto(UUID id,UUID secretariaId,String resultado,java.time.Instant creadoEn,List<RevisionAdministrativa.Item> items){static RevisionDto desde(RevisionAdministrativa r){return r==null?null:new RevisionDto(r.id(),r.secretariaId(),r.resultado(),r.creadoEn(),r.items());}}
 public record Detalle(SolicitudRecibidaDto solicitud,UUID estudianteId,int version,RevisionDto revision,DerivacionComisionDto derivacion) {}
 public record Comando(UUID revisionId,Integer versionEsperada,List<RevisionAdministrativa.Item> items) {}
 public record Resultado(RevisionDto revision,String estado,int version,boolean nuevo) {}
 public Bandeja listar(ContextoSecretaria c,String estado,int pagina,int tamanio){
  if(estado==null||!Set.of("","PRESENTADO","REQUISITOS_CONFORMES","RECHAZADO","DERIVADO_COMISION").contains(estado)||pagina<0||pagina>10000||tamanio<1||tamanio>50)throw new SolicitudException(400,"FILTRO_INVALIDO","Revisa el estado y la página solicitada.");
  var lista=revisiones.listar(c.escuelaId(),estado,tamanio+1,pagina*tamanio);return new Bandeja(lista.stream().limit(tamanio).toList(),pagina,tamanio,lista.size()>tamanio);
 }
 private SolicitudConstancia solicitud(UUID id,ContextoSecretaria c){return solicitudes.porEscuela(id,c.escuelaId()).orElseThrow(RevisarRequisitosUseCase::noDisponible);}
 private static SolicitudException noDisponible(){return new SolicitudException(404,"EXPEDIENTE_NO_DISPONIBLE","El expediente no está disponible.");}
 @Transactional(readOnly=true,isolation=Isolation.REPEATABLE_READ) public Detalle detalle(ContextoSecretaria c,UUID id){int version=revisiones.version(id,c.escuelaId(),false).orElseThrow(RevisarRequisitosUseCase::noDisponible);var s=solicitud(id,c);return new Detalle(SolicitudRecibidaDto.desde(s),s.estudianteId(),version,RevisionDto.desde(revisiones.buscar(id).orElse(null)),DerivacionComisionDto.desde(derivaciones.buscar(id).orElse(null)));}
 @Transactional public Resultado ejecutar(ContextoSecretaria c,UUID id,Comando cmd){
  if(cmd==null||cmd.revisionId()==null||cmd.versionEsperada()==null||cmd.versionEsperada()<0)throw new SolicitudException(400,"DATOS_INVALIDOS","La revisión necesita identificador y versión del expediente.");
  int version=revisiones.version(id,c.escuelaId(),true).orElseThrow(RevisarRequisitosUseCase::noDisponible);
  var s=solicitud(id,c);RevisionAdministrativa revision;
  try{revision=RevisionAdministrativa.crear(cmd.revisionId(),id,c.usuarioId(),cmd.versionEsperada(),s.documentos().stream().map(SolicitudConstancia.Documento::id).toList(),cmd.items());}catch(IllegalArgumentException e){throw new SolicitudException(400,"REVISION_INCOMPLETA",e.getMessage());}
  var anterior=revisiones.buscar(id);
  if(anterior.isPresent()){
   var old=anterior.get();if(old.id().equals(revision.id())&&old.secretariaId().equals(c.usuarioId())&&old.huella().equals(revision.huella()))return new Resultado(RevisionDto.desde(old),s.estado(),version,false);
   throw new SolicitudException(409,"YA_REVISADO","El expediente ya tiene una revisión administrativa. Actualiza para consultar el resultado.");
  }
  if(!s.estado().equals("PRESENTADO")||version!=cmd.versionEsperada())throw new SolicitudException(409,"EXPEDIENTE_CAMBIO","El expediente cambió. Actualiza antes de revisar.");
  revisiones.guardar(revision,c.escuelaId(),version);return new Resultado(RevisionDto.desde(revision),revision.estadoDestino(),version+1,true);
 }
}
