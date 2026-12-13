package pe.edu.untels.practia.expedientes.application.dto;
import java.util.UUID;
import java.time.Instant;
import pe.edu.untels.practia.expedientes.domain.model.DerivacionComision;
public record DerivacionComisionDto(UUID id,UUID revisionAdministrativaId,UUID escuelaId,UUID secretariaId,String destino,String observacion,Instant creadoEn){
 public static DerivacionComisionDto desde(DerivacionComision d){return d==null?null:new DerivacionComisionDto(d.id(),d.revisionAdministrativaId(),d.escuelaId(),d.secretariaId(),"Comisión de Prácticas de la Escuela",d.observacion(),d.creadoEn());}
}
