package pe.edu.untels.practia.evaluacion.application.usecase;
import java.util.*;
import org.springframework.stereotype.Service;
import pe.edu.untels.practia.evaluacion.application.port.SeguimientoInformePort;
@Service
public class ConsultarSeguimientoInformeUseCase {
    private final SeguimientoInformePort repo;
    public ConsultarSeguimientoInformeUseCase(SeguimientoInformePort r){repo=r;}
    public record Detalle(String estado,String docenteNombre,List<SeguimientoInformePort.Hito> historial,boolean historialLimitado){}
    private String visible(String estado){return switch(estado){case "OBSERVADO_DOCENTE","OBSERVACIONES_FORMALIZADAS"->"EN_REVISION";default->estado;};}
    public Detalle consultar(UUID expediente,UUID estudiante,UUID escuela){
        var i=repo.propio(expediente,estudiante,escuela).orElseThrow(()->new AsignacionException(404,"SEGUIMIENTO_NO_DISPONIBLE","El seguimiento académico no está disponible para tu cuenta."));
        var hitos=repo.historial(i.id(),201);
        return new Detalle(visible(i.estado()),i.docenteNombre(),hitos.stream().limit(200).map(h->new SeguimientoInformePort.Hito(h.id(),visible(h.estado()),h.fecha())).toList(),hitos.size()>200);
    }
}
