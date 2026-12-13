package pe.edu.untels.practia.evaluacion.domain.repository;
import java.util.*;
import pe.edu.untels.practia.evaluacion.domain.model.*;
public interface ComunicacionObservacionesRepository {
 record Fuente(FormalizacionObservaciones formalizacion,UUID estudianteId,String estado,String rutaPdf,ComunicacionObservaciones comunicacion) {}
 Optional<Fuente> buscar(UUID expediente,UUID escuela,UUID estudiante);
 List<Fuente> listar(UUID escuela,UUID estudiante,boolean pendientes,int limite,int offset);
 void bloquear(UUID expediente,UUID escuela);
 void guardar(ComunicacionObservaciones comunicacion,FormalizacionObservaciones formalizacion);
}
