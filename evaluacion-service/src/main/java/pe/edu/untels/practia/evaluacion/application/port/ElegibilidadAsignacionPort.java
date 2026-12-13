package pe.edu.untels.practia.evaluacion.application.port;
import java.util.UUID;
public interface ElegibilidadAsignacionPort {
 record Expediente(UUID id,UUID estudianteId,UUID escuelaId,UUID derivacionId,int version,String estado) {}
 record Docente(UUID id,String nombre,UUID escuelaId) {}
 Expediente expediente(UUID id,String token);
 Docente docente(UUID id,String token);
}
