package pe.edu.untels.practia.evaluacion.domain.repository;
import java.util.*;
import pe.edu.untels.practia.evaluacion.domain.model.FormalizacionObservaciones;
public interface FormalizacionObservacionesRepository {
 Optional<FormalizacionObservaciones> buscar(UUID revision,UUID escuela);
 void guardar(FormalizacionObservaciones formalizacion);
}
