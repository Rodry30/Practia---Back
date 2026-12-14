package pe.edu.untels.practia.evaluacion.application.port;
import java.util.*;import java.time.Instant;
public interface ChatInformePort {
 record Informe(UUID id,UUID expedienteId,UUID estudianteId,UUID docenteId,String docenteNombre,String nombreInforme){}
 record Mensaje(UUID id,UUID informeId,UUID remitenteId,long secuencia,String contenido,Instant fecha){}
 Optional<Informe> propio(UUID expediente,UUID actor,UUID escuela,boolean docente);
 List<Informe> listar(UUID actor,UUID escuela,boolean docente,int limite,int offset);
 void bloquear(UUID expediente,UUID escuela);
 Optional<Mensaje> mensaje(UUID id);
 List<Mensaje> mensajes(UUID informe,Long despues,Long antes,int limite);
 Mensaje guardar(UUID id,Informe informe,UUID remitente,String contenido);
}
