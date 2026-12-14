package pe.edu.untels.practia.evaluacion.domain.repository;
import java.util.*;
import pe.edu.untels.practia.evaluacion.domain.model.EnvioInforme;
public interface EnvioInformeRepository {
 Optional<EnvioInforme> buscar(UUID expediente,UUID escuela);
 default Optional<EnvioInforme> buscarEntregado(UUID exp,UUID escuela){return buscar(exp,escuela);}
 Optional<EnvioInforme> buscarDocente(UUID informe,UUID docente,UUID escuela);
 List<EnvioInforme> listarDocente(UUID docente,UUID escuela,int limite,int offset);
 void bloquear(UUID expediente,UUID escuela);
 void guardar(EnvioInforme envio);
}
