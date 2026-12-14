package pe.edu.untels.practia.evaluacion.application.port;
import java.util.*;
import java.time.Instant;
public interface SeguimientoInformePort {
    record Informe(UUID id,String estado,String docenteNombre){}
    record Hito(UUID id,String estado,Instant fecha){}
    Optional<Informe> propio(UUID expediente,UUID estudiante,UUID escuela);
    List<Hito> historial(UUID informe,int limite);
}
