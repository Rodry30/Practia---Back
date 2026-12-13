package pe.edu.untels.practia.expedientes.application.usecase;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.untels.practia.expedientes.application.dto.*;
import pe.edu.untels.practia.expedientes.domain.model.*;
import pe.edu.untels.practia.expedientes.domain.repository.*;
@Service public class DerivarExpedienteUseCase {
 private final SolicitudRepository solicitudes;private final RevisionAdministrativaRepository revisiones;private final DerivacionComisionRepository derivaciones;
 public DerivarExpedienteUseCase(SolicitudRepository s,RevisionAdministrativaRepository r,DerivacionComisionRepository d){solicitudes=s;revisiones=r;derivaciones=d;}
 public record Comando(UUID derivacionId,Integer versionEsperada,String observacion) {}
 public record Resultado(DerivacionComisionDto derivacion,String estado,int version,boolean nuevo) {}
 @Transactional public Resultado ejecutar(ContextoSecretaria c,UUID id,Comando cmd){
  if(cmd==null||cmd.derivacionId()==null||cmd.versionEsperada()==null||cmd.versionEsperada()<0||cmd.observacion()!=null&&cmd.observacion().trim().length()>1000)throw new SolicitudException(400,"DATOS_INVALIDOS","Revisa el identificador, la versión y la observación (hasta 1000 caracteres).");
  int version=revisiones.version(id,c.escuelaId(),true).orElseThrow(()->new SolicitudException(404,"EXPEDIENTE_NO_DISPONIBLE","El expediente no está disponible."));
  var s=solicitudes.porEscuela(id,c.escuelaId()).orElseThrow(()->new SolicitudException(404,"EXPEDIENTE_NO_DISPONIBLE","El expediente no está disponible."));
  var revision=revisiones.buscar(id).orElse(null);
  if(!DerivacionComision.revisionCompletaConforme(s,revision))throw new SolicitudException(409,"REQUISITOS_NO_CONFORMES","El expediente necesita una revisión completa con todos los requisitos conformes.");
  var d=DerivacionComision.crear(cmd.derivacionId(),id,revision.id(),c.escuelaId(),c.usuarioId(),cmd.versionEsperada(),cmd.observacion());
  var anterior=derivaciones.buscar(id);
  if(anterior.isPresent()){
   var old=anterior.get();if(old.id().equals(d.id())&&old.secretariaId().equals(c.usuarioId())&&old.huella().equals(d.huella()))return new Resultado(DerivacionComisionDto.desde(old),s.estado(),version,false);
   throw new SolicitudException(409,"YA_DERIVADO","El expediente ya fue derivado a la Comisión. Actualiza para consultar su registro.");
  }
  if(!s.estado().equals("REQUISITOS_CONFORMES")||version!=cmd.versionEsperada())throw new SolicitudException(409,"EXPEDIENTE_CAMBIO","El expediente cambió. Actualiza antes de derivarlo.");
  derivaciones.guardar(d,version);return new Resultado(DerivacionComisionDto.desde(d),"DERIVADO_COMISION",version+1,true);
 }
}
