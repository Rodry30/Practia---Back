package pe.edu.untels.practia.expedientes.domain.repository;
import java.util.*;import pe.edu.untels.practia.expedientes.domain.model.ConstanciaEmitida;
public interface ConstanciaRepository {
 Optional<ConstanciaEmitida> buscar(UUID expediente,UUID escuela);
 List<ConstanciaEmitida> listar(UUID escuela,int limite,int offset);
 List<ConstanciaEmitida> listarPropias(UUID estudiante,UUID escuela,int limite,int offset);
 void guardar(ConstanciaEmitida constancia);
}
