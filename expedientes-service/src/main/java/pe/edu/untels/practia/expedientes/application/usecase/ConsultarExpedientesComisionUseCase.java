package pe.edu.untels.practia.expedientes.application.usecase;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;
import pe.edu.untels.practia.expedientes.application.dto.*;
import pe.edu.untels.practia.expedientes.domain.model.*;
import pe.edu.untels.practia.expedientes.domain.repository.*;
@Service public class ConsultarExpedientesComisionUseCase {
 private final DerivacionComisionRepository derivaciones;private final RevisionAdministrativaRepository revisiones;private final SolicitudRepository solicitudes;
 public ConsultarExpedientesComisionUseCase(DerivacionComisionRepository d,RevisionAdministrativaRepository r,SolicitudRepository s){derivaciones=d;revisiones=r;solicitudes=s;}
 public record Bandeja(List<DerivacionComisionRepository.Resumen> expedientes,int pagina,int tamanio,boolean hayMas) {}
 public Bandeja listar(ContextoComision c,int pagina,int tamanio){if(pagina<0||pagina>10000||tamanio<1||tamanio>50)throw new SolicitudException(400,"FILTRO_INVALIDO","Revisa la página y el tamaño solicitados.");var result=derivaciones.listar(c.escuelaId(),tamanio+1,pagina*tamanio);return new Bandeja(result.stream().limit(tamanio).toList(),pagina,tamanio,result.size()>tamanio);}
 @Transactional(readOnly=true,isolation=Isolation.REPEATABLE_READ) public RevisarRequisitosUseCase.Detalle detalle(ContextoComision c,UUID id){
  var s=solicitudes.porEscuela(id,c.escuelaId()).orElseThrow(ConsultarExpedientesComisionUseCase::noDisponible);
  var d=derivaciones.buscar(id).filter(x->x.escuelaId().equals(c.escuelaId())).orElseThrow(ConsultarExpedientesComisionUseCase::noDisponible);
  int version=revisiones.version(id,c.escuelaId(),false).orElseThrow(ConsultarExpedientesComisionUseCase::noDisponible);
  return new RevisarRequisitosUseCase.Detalle(SolicitudRecibidaDto.desde(s),s.estudianteId(),version,RevisarRequisitosUseCase.RevisionDto.desde(revisiones.buscar(id).orElse(null)),DerivacionComisionDto.desde(d));
 }
 @Transactional(readOnly=true,isolation=Isolation.REPEATABLE_READ) public SolicitudConstancia.Documento documento(ContextoComision c,UUID id,UUID docId){
  var s=solicitudes.porEscuela(id,c.escuelaId()).orElseThrow(ConsultarExpedientesComisionUseCase::noDisponible);
  derivaciones.buscar(id).filter(x->x.escuelaId().equals(c.escuelaId())).orElseThrow(ConsultarExpedientesComisionUseCase::noDisponible);
  return s.documentos().stream().filter(x->x.id().equals(docId)).findFirst().orElseThrow(ConsultarExpedientesComisionUseCase::noDisponible);
 }
 private static SolicitudException noDisponible(){return new SolicitudException(404,"EXPEDIENTE_NO_DISPONIBLE","El expediente no está disponible para la Comisión.");}
}
