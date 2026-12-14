package pe.edu.untels.practia.expedientes.application.usecase;
import java.util.*;
import java.time.Instant;
import org.springframework.stereotype.Service;
import pe.edu.untels.practia.expedientes.application.dto.ContextoEstudiante;
import pe.edu.untels.practia.expedientes.application.port.SeguimientoSolicitudPort;
import pe.edu.untels.practia.expedientes.domain.repository.*;
@Service
public class ConsultarSeguimientoSolicitudUseCase {
    private final SolicitudRepository solicitudes;
    private final RevisionAdministrativaRepository revisiones;
    private final SeguimientoSolicitudPort seguimiento;
    public ConsultarSeguimientoSolicitudUseCase(SolicitudRepository s,RevisionAdministrativaRepository r,SeguimientoSolicitudPort p){solicitudes=s;revisiones=r;seguimiento=p;}
    public record Pagina(List<SeguimientoSolicitudPort.Resumen> solicitudes,int pagina,int tamanio,boolean hayMas){}
    public record ItemRevision(UUID documentoId,String tipo,boolean conforme,String observacion){}
    public record Revision(String resultado,Instant fecha,List<ItemRevision> items){}
    public record Detalle(UUID id,String numero,String asunto,String estado,Instant presentadoEn,Revision revision,List<SeguimientoSolicitudPort.Hito> historial,boolean historialLimitado){}
    public Pagina listar(ContextoEstudiante c,int pagina,int tamanio){
        if(pagina<0||pagina>10000||tamanio<1||tamanio>50)throw new SolicitudException(400,"PAGINA_INVALIDA","Revisa la página solicitada.");
        var lista=seguimiento.listar(c.usuarioId(),c.escuelaId(),tamanio+1,pagina*tamanio);
        return new Pagina(lista.stream().limit(tamanio).toList(),pagina,tamanio,lista.size()>tamanio);
    }
    public Detalle consultar(ContextoEstudiante c,UUID id){
        var s=solicitudes.propia(id,c.usuarioId(),c.escuelaId()).orElseThrow(()->new SolicitudException(404,"SOLICITUD_NO_DISPONIBLE","La solicitud no está disponible para tu cuenta."));
        var revision=revisiones.buscar(id).map(r->new Revision(r.resultado(),r.creadoEn(),r.items().stream().map(i->new ItemRevision(i.documentoId(),s.documentos().stream().filter(d->d.id().equals(i.documentoId())).map(d->d.tipo()).findFirst().orElse("Documento"),Boolean.TRUE.equals(i.conforme()),i.observacion())).toList())).orElse(null);
        var hitos=seguimiento.historial(id,c.usuarioId(),c.escuelaId(),201);
        return new Detalle(id,s.numero(),s.asunto(),s.estado(),s.presentadoEn(),revision,hitos.stream().limit(200).toList(),hitos.size()>200);
    }
}
