package pe.edu.untels.practia.evaluacion.domain.repository;
import java.util.*;
import pe.edu.untels.practia.evaluacion.domain.model.AsignacionCalificador;
public interface AsignacionCalificadorRepository {
 Optional<AsignacionCalificador> buscar(UUID expedienteId,UUID escuelaId);
 void bloquear(UUID expedienteId,UUID escuelaId);
 void guardar(AsignacionCalificador asignacion);
}
